package testarchitecttraining;

import constant.Constant;
import constant.MainMenu;
import constant.PaymentMethod;
import constant.ViewMode;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.Product;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;
import static utils.TextUtils.normalizeText;

/**
 * Test case list: TC_01, TC_02, TC_03.
 */

public class BuyItemTest extends TestBase {
    @Test(description = "TC_01 - Verify users can buy an item successfully")
    public void TC01() {

        ReportLog.info("Precondition: Register a valid account");
        Account account = AccountFlow.registerAndAutoLogin();
        BillingInfo billing = DataFactory.randomBillingInfo(account.getEmail());

        ReportLog.info("Open Electronic Components & Supplies");
        ProductListPage productListPage = new HomePage().gotoDepartment(Constant.DEPARTMENT_ELECTRONIC);

        // 1. Open browser and go to https://demo.testarchitect.com/
        // 2. Login with valid credentials
        // 3. Navigate to All departments section
        // 4. Select Electronic Components & Supplies
        // 5. Verify the items should be displayed as a grid

        ReportLog.step("Verify products are displayed as GRID", () -> {
            assertEquals(productListPage.getViewMode(), ViewMode.GRID, "Product are not displayed as grid");
        });

        // 6. Switch view to list
        // 7. Verify the items should be displayed as a list

        ReportLog.step("Switch to LIST and verify the view", () -> {
            productListPage.switchView(ViewMode.LIST);

            assertEquals(productListPage.getViewMode(), ViewMode.LIST, "Products are not displayed as LIST");

        });

        // 8. Select any item randomly to purchase
        // 9. Click 'Add to Cart'
        // 10. Go to the cart
        // 11. Verify item details in mini content

        ReportLog.info("Select a random product and add it to cart");

        Product product = productListPage.addRandomProductToCart();
        List<Product> expectedProducts = List.of(product);

        ReportLog.step("Verify product details in mini cart", () -> {
            SoftAssert assertions = new SoftAssert();
            assertSameProducts(assertions, productListPage.getMiniCartProducts(), expectedProducts, "Product is not displayed in Mini Cart");
            assertions.assertAll();
        });


        // 12. Click on Checkout
        // 13. Verify Checkout page displays
        // 14. Verify item details in order
        ReportLog.info("Proceed to checkout");
        CheckoutPage checkoutPage = productListPage.clickMiniCartCheckout();

        ReportLog.step("Verify product details in order summary", () -> {
            SoftAssert assertions = new SoftAssert();

            assertSameProducts(assertions, checkoutPage.getProducts(), expectedProducts, "Product is not displayed in Your Order Summary");
            assertions.assertAll();

        });

        // 15. Fill the billing details with default payment method

        ReportLog.step("Fill billing details", () -> {
            checkoutPage.fillBillingDetails(billing);
        });

        // 16. Click on PLACE ORDER, Verify Order status page displays

        ReportLog.info("Place order");
        OrderReceivedPage orderReceivedPage = checkoutPage.placeOrder();

        ReportLog.step("Verify order confirmation message", () -> {
            assertEquals(orderReceivedPage.getMessage(), Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message is not displayed correctly");
        });

        // 17. Verify the Order details with billing and item information

        ReportLog.step("Verify purchased products in order details", () -> {
            SoftAssert assertions = new SoftAssert();

            assertSameProducts(assertions, orderReceivedPage.getProducts(), expectedProducts, "Order details are not correct");

            assertions.assertAll();
        });
        ReportLog.step("Verify billing details in order", () -> {
            SoftAssert assertions = new SoftAssert();

            String actualBilling = normalizeText(orderReceivedPage.getBillingAddressText());

            String fullName = billing.getFirstName() + " " + billing.getLastName();

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(fullName)),
                    "Billing full name is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getStreetAddress())),
                    "Billing street address is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getCity())),
                    "Billing city is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getCountry())),
                    "Billing country is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getPhoneNumber())),
                    "Billing phone number is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getEmail())),
                    "Billing email is incorrect"
            );

            assertions.assertAll();
        });
    }

    @Test(description = "TC_02 - Verify users can buy multiple item successfully")
    public void TC02() {

        //Define Page Objects:
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        List<Product> products = new ArrayList<>();

        // Precondition: User is logged in
        // 1. Open browser and go to https://demo.testarchitect.com/
        // 2. Login with valid credentials
        ReportLog.info("Step 1-2: Register a new account (auto-login)");
        Account account = AccountFlow.registerAndAutoLogin();
        ReportLog.info("Registered account: " + account.getEmail());
        BillingInfo billing = DataFactory.randomBillingInfo(account.getEmail());

        // 3. Go to Shop page
        ReportLog.step("Step 3: Go to Shop page", () -> homePage.gotoMenu(MainMenu.SHOP));

        // 4. Select multiple items and add to cart
        ReportLog.step("Step 4: Add 3 different products to cart", () -> {
            products.addAll(shopPage.addDistinctProductsToCart(3));
            ReportLog.info("Products added: " + products);
        });

        // 5. Go to the cart and verify all selected items
        ReportLog.step("Step 5: Go to Cart page", shopPage::gotoCart);
        ReportLog.verify("Step 5: Verify all selected items appear in Cart page", () -> {
            List<Product> actualProducts = cartPage.getProducts();
            ReportLog.info("Cart page has " + actualProducts.size() + " products.");
            assertSameProducts(actualProducts, products, "Cart page");
        });

        // 6. Proceed to checkout and confirm order
        ReportLog.step("Step 6: Proceed to checkout", cartPage::proceedToCheckout);
        ReportLog.step("Step 6: Fill billing details", () -> checkoutPage.fillBillingDetails(billing));
        ReportLog.step("Step 6: Place order", checkoutPage::placeOrder);

        // 7. Verify order confirmation message
        ReportLog.verify("Step 7: Verify order confirmation message is displayed", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE,
                    "Order confirmation message is not displayed correctly");
        });

        // VP: All selected items are purchased, and order confirmation is received
        ReportLog.verify("Step 7 VP: Verify all selected products are in the order details", () ->
                assertSameProducts(orderReceivedPage.getProducts(), products, "Order details"));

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
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        List<Product> product = new ArrayList<>();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();

        // Precondition: User is logged in
        //1. Open browser and go to https://demo.testarchitect.com/
        //2. Login with valid credentials
        ReportLog.step("Step 1-2: Register", () -> {
            Account account = AccountFlow.registerAndAutoLogin();
            ReportLog.info("Registered account: " + account.getEmail());
            billing.set(DataFactory.randomBillingInfo(account.getEmail()));
        });

        //3. Go to Shop page
        ReportLog.step("Step 3: Go to Shop page", () -> homePage.gotoMenu(MainMenu.SHOP));

        //4. Select an item and add to cart
        ReportLog.step("Step 4: Add an item to cart", () -> {
            product.add(shopPage.addRandomProductToCart());
            ReportLog.info("Product added: " + product);
        });

        //5. Go to Checkout page
        ReportLog.step("Step 5: Go to Checkout page", shopPage::clickMiniCartCheckout);

        //6. Choose a different payment method (Direct bank transfer, Cash on delivery)
        ReportLog.step("Step 6: Choose a different payment method (Direct bank transfer, Cash on delivery)", () -> {
            checkoutPage.fillBillingDetails(billing.get());
            checkoutPage.selectPaymentMethod(paymentMethod);
        });

        //7. Complete the payment process
        ReportLog.step("Step 7: Complete the payment process", checkoutPage::placeOrder);

        //8. Verify order confirmation message
        ReportLog.verify("Step 8: Verify order confirmation message", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE,
                    "Order confirmation message is not displayed correctly");
        });

        //VP: Payment is processed successfully for each available method
        ReportLog.verify("Step 8 VP: Payment is processed successfully for each available method", () -> {
            String actualPaymentMethod = orderReceivedPage.getOrderInfo().getPaymentMethod();
            ReportLog.info("Actual payment method: " + actualPaymentMethod);
            assertEquals(actualPaymentMethod, paymentMethod.getLabel(), "Payment method on the Order received page is incorrect.");

            List<Product> actualProduct = orderReceivedPage.getProducts();
            ReportLog.info("Actual product list: " + actualProduct);
            assertSameProducts(actualProduct, product, "Order details are not the same");
        });

        ReportLog.assertAll();
    }

}
