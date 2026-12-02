package testarchitecttraining;

import constant.Constant;
import constant.MainMenu;
import constant.PaymentMethod;
import constant.ViewMode;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import models.Product;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.OrderAssert.assertBillingAddress;
import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

/**
 * Test case list: TC_01, TC_02, TC_03, TC_06.
 */

public class BuyItemTest extends TestBase {
    private static final int NUMBER_OF_ITEMS = 3;

    @Test(description = "TC_01 - Verify users can buy an item successfully")
    public void TC01() {

        // Defines variable:
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage productListPage = new ProductListPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();
        List<Product> expectedProducts = new ArrayList<>();

        ReportLog.step("Step 1-2: Navigate to TA Demo and login with valid account", () -> {
            ReportLog.info("Precondition: Register a valid account");
            Account account = AccountFlow.registerAndLoginWithPassword();
            billing.set(DataFactory.randomVnBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 3-4: Open Electronic Components & Supplies category page", () -> {
            myAccountPage.gotoDepartment(Constant.DEPARTMENT_ELECTRONIC);
        });

        ReportLog.verify("Step 5: Verify products are displayed as GRID", () -> {
            ViewMode actualView = productListPage.getViewMode();
            ReportLog.info("Actual view mode: " + actualView);
            assertEquals(actualView, ViewMode.GRID, "Default view of the product list:");
        });

        ReportLog.step("Step 6: Switch view to list", () -> {
            productListPage.switchView(ViewMode.LIST);
        });

        ReportLog.verify("Step 7: Verify the items should be displayed as a list", () -> {
            ViewMode actualView = productListPage.getViewMode();
            ReportLog.info("Actual view mode: " + actualView);
            assertEquals(actualView, ViewMode.LIST, "Default view of the product list:");
        });

        ReportLog.step("Step 8-9: Select a random product and add it to cart", () -> {
            Product product = productListPage.addRandomProductToCart();
            expectedProducts.add(product);
            ReportLog.info("Added product: " + product);
        });

        ReportLog.verify("Step 10-11: Verify product details in mini cart", () -> {
            assertSameProducts(productListPage.getMiniCartProducts(), expectedProducts, "Mini Cart");
        });

        ReportLog.step("Step 12: Proceed to checkout", productListPage::clickMiniCartCheckout);

        ReportLog.verify("Step 13-14: Verify product details in Checkout page", () -> {
            assertSameProducts(checkoutPage.getProducts(), expectedProducts, "Checkout - Your order");
        });

        ReportLog.step("Step 15. Fill billing details with default payment method", () -> {
            checkoutPage.fillBillingDetails(billing.get());
            ReportLog.info("Payment method: " + checkoutPage.getSelectedPaymentMethod());
        });

        ReportLog.step("Step 16: Place order", () -> {
            checkoutPage.placeOrder();
            OrderInfo order = orderReceivedPage.getOrderInfo();
            ReportLog.info("Order placed: #" + order.getNumber() + ", total " + order.getTotal()
                    + ", payment method " + order.getPaymentMethod());
        });

        ReportLog.verify("Step 16: Verify order confirmation message", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message");
        });

        ReportLog.verify("Step 17: Verify the Order details with billing and item information", () -> {
            ReportLog.info("Verify purchased products in order details:");
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");

            ReportLog.info("Verify order total:");
            BigDecimal actualTotal = orderReceivedPage.getOrderInfo().getTotal();
            BigDecimal expectedTotal = PriceUtils.totalOf(expectedProducts);
            ReportLog.info("Order total: actual " + actualTotal + ", expected " + expectedTotal);
            assertEquals(actualTotal, expectedTotal, "Order summary: order total");

            ReportLog.info("Verify billing address:");
            SoftAssert softAssert = new SoftAssert();
            String actualBillingAdd = orderReceivedPage.getBillingAddressText();
            ReportLog.info("Actual billing address: " + actualBillingAdd);
            assertBillingAddress(softAssert, actualBillingAdd, billing.get());
            softAssert.assertAll();
        });

        ReportLog.assertAll();
    }

    @Test(description = "TC_06 - Verify a guest can place an order")
    public void TC06() {
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();

        ReportLog.step("Open the home page as a guest", homePage::open);

        ReportLog.step("Navigate to the Shop page", homePage::gotoShop);

        ReportLog.step("Add the first product to the cart and open the Cart page", () -> {
            shopPage.addProductToCart(1);
            shopPage.gotoCart();
        });

        ReportLog.step("Proceed from Cart to Checkout", cartPage::proceedToCheckout);

        BillingInfo billing = DataFactory.randomVnBillingInfo("guest@example.com");
        ReportLog.step("Fill in guest billing details", () -> checkoutPage.fillBillingDetails(billing));

        ReportLog.step("Place the order as a guest", checkoutPage::placeOrder);

        ReportLog.verify("Verify the order confirmation message", () -> {
            assertEquals(
                    orderReceivedPage.getMessage(),
                    Constant.ORDER_RECEIVED_MESSAGE,
                    "Guest order confirmation message is incorrect"
            );
        });

        ReportLog.assertAll();
    }

    @Test(description = "TC_02 - Verify users can buy multiple item successfully")
    public void TC02() {

        //Define variable:
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();
        List<Product> expectedProducts = new ArrayList<>();

        ReportLog.step("Step 1-2: Navigate to TA Demo and login with valid account", () -> {
            ReportLog.info("Precondition: Register a valid account");
            Account account = AccountFlow.registerAndLoginWithPassword();
            billing.set(DataFactory.randomVnBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 3: Go to Shop page", () -> {
            myAccountPage.gotoMenu(MainMenu.SHOP);
        });

        ReportLog.step("Step 4: Select multiple items and add to cart", () -> {
            expectedProducts.addAll(shopPage.addDistinctProductsToCart(NUMBER_OF_ITEMS));
            ReportLog.info("Added products: " + expectedProducts);
        });

        ReportLog.step("Step 5: Go to the cart", shopPage::gotoCart);

        ReportLog.verify("Step 5: Verify all selected items are in the cart", () -> {
            assertSameProducts(cartPage.getProducts(), expectedProducts, "Cart");
        });

        ReportLog.step("Step 6: Proceed to checkout and fill billing details", () -> {
            cartPage.proceedToCheckout();
            checkoutPage.fillBillingDetails(billing.get());
            ReportLog.info("Payment method: " + checkoutPage.getSelectedPaymentMethod());
        });

        ReportLog.step("Step 6: Confirm order", () -> {
            checkoutPage.placeOrder();
            OrderInfo order = orderReceivedPage.getOrderInfo();
            ReportLog.info("Order placed: #" + order.getNumber() + ", total " + order.getTotal()
                    + ", payment method " + order.getPaymentMethod());
        });

        ReportLog.verify("Step 7: Verify order confirmation message", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message");
        });

        ReportLog.verify("VP: Verify all selected items are purchased", () -> {
            ReportLog.info("Verify purchased products in order details:");
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");

            ReportLog.info("Verify order total:");
            BigDecimal actualTotal = orderReceivedPage.getOrderInfo().getTotal();
            BigDecimal expectedTotal = PriceUtils.totalOf(expectedProducts);

            ReportLog.info("Order total: actual " + actualTotal + ", expected " + expectedTotal);
            assertEquals(actualTotal, expectedTotal, "Order summary: order total");
        });

        ReportLog.assertAll();
    }

    /**
     * DataProvider for TC03.
     */
    @DataProvider(name = "paymentMethods")
    public Object[][] paymentMethods() {
        return new Object[][]{
                {PaymentMethod.DIRECT_BANK_TRANSFER},
                {PaymentMethod.CASH_ON_DELIVERY},
        };
    }

    @Test(description = "TC03 - Verify users can buy an item using different payment methods (all payment methods)",
            dataProvider = "paymentMethods")
    public void TC03(PaymentMethod paymentMethod) {
        //Define Page Objects:
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();
        List<Product> expectedProducts = new ArrayList<>();

        ReportLog.info("Payment method under test: " + paymentMethod.getLabel());

        ReportLog.step("Step 1-2: Navigate to TA Demo and login with valid account", () -> {
            ReportLog.info("Precondition: Register a valid account");
            Account account = AccountFlow.registerAndLoginWithPassword();
            billing.set(DataFactory.randomUsBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 3: Go to Shop page", () -> {
            myAccountPage.gotoMenu(MainMenu.SHOP);
        });

        ReportLog.step("Step 4: Select an item and add to cart", () -> {
            Product product = shopPage.addRandomProductToCart();
            expectedProducts.add(product);
            ReportLog.info("Added product: " + product);
        });

        ReportLog.step("Step 5: Go to Checkout page", shopPage::clickMiniCartCheckout);

        ReportLog.step("Step 6: Fill billing details and choose payment method: " + paymentMethod.getLabel(), () -> {
            checkoutPage.fillBillingDetails(billing.get());
            checkoutPage.selectPaymentMethod(paymentMethod);
        });

        ReportLog.verify("Step 6: Verify the chosen payment method is selected", () -> {
            PaymentMethod actualMethod = checkoutPage.getSelectedPaymentMethod();
            ReportLog.info("Selected payment method: " + actualMethod);
            assertEquals(actualMethod, paymentMethod, "Selected payment method on Checkout page");
        });

        ReportLog.step("Step 7: Complete the payment process", () -> {
            checkoutPage.placeOrder();
            OrderInfo order = orderReceivedPage.getOrderInfo();
            ReportLog.info("Order placed: #" + order.getNumber() + ", total " + order.getTotal()
                    + ", payment method " + order.getPaymentMethod());
        });

        ReportLog.verify("Step 8: Verify order confirmation message", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message");
        });

        ReportLog.verify("VP: Verify payment is processed with the chosen method", () -> {
            String actualPaymentMethod = orderReceivedPage.getOrderInfo().getPaymentMethod();
            ReportLog.info("Payment method on order: actual " + actualPaymentMethod
                    + ", expected " + paymentMethod.getLabel());
            assertEquals(actualPaymentMethod, paymentMethod.getLabel(), "Payment method on Order received page");

            ReportLog.info("Verify purchased product in order details:");
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");
        });

        ReportLog.assertAll();
    }

}
