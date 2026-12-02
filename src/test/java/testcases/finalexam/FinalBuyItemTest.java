package finalexam;

import constant.Constant;
import constant.ViewMode;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import models.Product;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import testarchitecttraining.CheckoutPage;
import testarchitecttraining.MyAccountPage;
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
import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

/**
 * FINAL EXAM - Buy item test cases.
 *
 * FINAL TC01 is a sample. It follows the same flow as exercise TC01
 * so you can see how a final-exam test is set up.
 *
 * Rules for final-exam tests:
 * - Put every final test class in this package (testcases/finalexam) and name it Final<Feature>Test.
 * - Start the @Test description with "[FINAL]" so the ExtentReport shows it is an exam test.
 * - Reuse page objects, flows and assertions from the exercise code. Do not copy them here.
 * - Add the class and method to suites/final-exam.xml.
 */
public class FinalBuyItemTest extends TestBase {

    @Test(description = "[FINAL] TC_01 - Verify users can buy an item successfully")
    public void TC01() {

        // Define page objects and test data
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

        ReportLog.verify("Step 7: Verify the items are displayed as a list", () -> {
            ViewMode actualView = productListPage.getViewMode();
            ReportLog.info("Actual view mode: " + actualView);
            assertEquals(actualView, ViewMode.LIST, "View of the product list after switching:");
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

        ReportLog.step("Step 15: Fill billing details with default payment method", () -> {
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

        ReportLog.verify("Step 17: Verify the order details with billing and item information", () -> {
            ReportLog.info("Verify purchased products in order details:");
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");

            ReportLog.info("Verify order total:");
            BigDecimal actualTotal = orderReceivedPage.getOrderInfo().getTotal();
            BigDecimal expectedTotal = PriceUtils.totalOf(expectedProducts);
            ReportLog.info("Order total: actual " + actualTotal + ", expected " + expectedTotal);
            assertEquals(actualTotal, expectedTotal, "Order summary: order total");

            ReportLog.info("Verify billing address:");
            SoftAssert softAssert = new SoftAssert();
            String actualBillingAddress = orderReceivedPage.getBillingAddressText();
            ReportLog.info("Actual billing address: " + actualBillingAddress);
            assertBillingAddress(softAssert, actualBillingAddress, billing.get());
            softAssert.assertAll();
        });

        ReportLog.assertAll();
    }
}
