package finalexam;

import constant.Constant;
import constant.MainMenu;
import constant.PaymentMethod;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import models.Product;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import testarchitecttraining.CartPage;
import testarchitecttraining.CheckoutPage;
import testarchitecttraining.MyAccountPage;
import testarchitecttraining.OrderHistoryPage;
import testarchitecttraining.OrderReceivedPage;
import testarchitecttraining.ProductListPage;
import testarchitecttraining.TestBase;
import utils.DataFactory;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.OrderAssert.assertBillingAddress;
import static assertions.OrderAssert.assertOrderHistoryDetails;
import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

/**
 * Claude-AI: FINAL EXAM - Question 1.
 * A newly registered user buys a product, pays, and sees the order in order history.
 */
public class FinalRegisteredUserOrderTest extends TestBase {

    @Test(description = "[FINAL] Question 1 - Verify that a newly registered user can purchase a product, "
            + "complete payment, and view the order in order history")
    public void Q1() {

        // Claude-AI: define page objects and test data.
        // AtomicReference keeps a value we get inside one step ( () -> {...} ) so later steps can use it.
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        OrderHistoryPage orderHistoryPage = new OrderHistoryPage();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();
        AtomicReference<OrderInfo> placedOrder = new AtomicReference<>();
        List<Product> expectedProducts = new ArrayList<>();

        // The payment method is picked once at the start, so the report shows it clearly.
        PaymentMethod paymentMethod = DataFactory.randomPaymentMethod();
        ReportLog.info("Payment method picked at random: " + paymentMethod.getLabel());

        ReportLog.step("Precondition + Step 1: Register a new account, then log in with it", () -> {
            // The long way: register > set password from the mail > log in with that password.
            Account account = AccountFlow.registerAndLoginWithPassword();
            billing.set(DataFactory.randomUsBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 2: Navigate to the Shop page", () -> {
            myAccountPage.gotoMenu(MainMenu.SHOP);
        });

        ReportLog.step("Step 3: Select any item randomly and click Add to cart", () -> {
            Product product = shopPage.addRandomProductToCart();
            expectedProducts.add(product);
            ReportLog.info("Added product: " + product);
        });

        ReportLog.verify("Step 4: Verify the item quantity displayed in the mini cart", () -> {
            // assertSameProducts() compares name, price AND quantity (1) of every line.
            assertSameProducts(shopPage.getMiniCartProducts(), expectedProducts, "Mini cart");
        });

        ReportLog.step("Step 5: Open the Cart page and click Proceed to checkout", () -> {
            shopPage.gotoCart();
            cartPage.proceedToCheckout();
        });

        ReportLog.verify("Step 6: Verify the order details on the Checkout page", () -> {
            assertSameProducts(checkoutPage.getProducts(), expectedProducts, "Checkout - Your order");
        });

        ReportLog.step("Step 7: Fill in billing details, select payment method '" + paymentMethod.getLabel()
                + "' and click PLACE ORDER", () -> {
            checkoutPage.fillBillingDetails(billing.get());
            checkoutPage.selectPaymentMethod(paymentMethod);
            checkoutPage.placeOrder();
            placedOrder.set(orderReceivedPage.getOrderInfo());
            OrderInfo order = placedOrder.get();
            ReportLog.info("Order placed: #" + order.getNumber() + ", date " + order.getDate()
                    + ", total " + order.getTotal() + ", payment method " + order.getPaymentMethod());
        });

        ReportLog.verify("Step 8: Verify the Order received page shows the order confirmation message", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message");
        });

        ReportLog.verify("Step 8: Verify item information on the Order received page", () -> {
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");

            BigDecimal actualTotal = placedOrder.get().getTotal();
            BigDecimal expectedTotal = PriceUtils.totalOf(expectedProducts);
            ReportLog.info("Order total: actual " + actualTotal + ", expected " + expectedTotal);
            assertEquals(actualTotal, expectedTotal, "Order total");

            String actualPayment = placedOrder.get().getPaymentMethod();
            ReportLog.info("Payment method: actual " + actualPayment + ", expected " + paymentMethod.getLabel());
            assertEquals(actualPayment, paymentMethod.getLabel(), "Payment method on Order received page");
        });

        ReportLog.verify("Step 8: Verify billing details on the Order received page", () -> {
            String actualBillingAddress = orderReceivedPage.getBillingAddressText();
            ReportLog.info("Actual billing address: " + actualBillingAddress.replace("\n", " | "));
            SoftAssert softAssert = new SoftAssert();
            assertBillingAddress(softAssert, actualBillingAddress, billing.get());
            softAssert.assertAll();
        });

        ReportLog.step("Step 9: Navigate to My Account and open the Orders page", () -> {
            orderReceivedPage.gotoMyAccount();
            myAccountPage.gotoOrders();
        });

        ReportLog.verify("Step 10: Verify the new order appears in the order history", () -> {
            OrderInfo expected = placedOrder.get();
            String number = expected.getNumber();
            ReportLog.info("Look for order #" + number + " in the order history");
            String actualDate = orderHistoryPage.getOrderDate(number);
            BigDecimal actualTotal = orderHistoryPage.getOrderTotal(number);
            assertOrderHistoryDetails(actualDate, actualTotal, expected);
        });

        ReportLog.assertAll();
    }
}
