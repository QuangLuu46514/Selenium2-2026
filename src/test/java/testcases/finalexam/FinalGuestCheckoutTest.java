package finalexam;

import constant.BillingField;
import constant.Constant;
import core.report.ReportLog;
import models.BillingInfo;
import models.Product;
import org.testng.annotations.Test;
import testarchitecttraining.CartPage;
import testarchitecttraining.CheckoutPage;
import testarchitecttraining.HomePage;
import testarchitecttraining.OrderReceivedPage;
import testarchitecttraining.ProductListPage;
import testarchitecttraining.TestBase;
import utils.DataFactory;

import java.util.ArrayList;
import java.util.List;

import static assertions.CheckoutAssert.assertHighlightedFields;
import static assertions.CheckoutAssert.assertRequiredFieldErrors;
import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

/**
 * Claude-AI: FINAL EXAM - Question 2.
 * A guest buys several products: first gets errors for blank mandatory fields, then completes the order.
 */
public class FinalGuestCheckoutTest extends TestBase {
    private static final int NUMBER_OF_ITEMS = 2;

    @Test(description = "[FINAL] Question 2 - Verify that a guest user can purchase multiple products "
            + "and receive validation errors when mandatory checkout fields are blank")
    public void Q2() {

        // Claude-AI: define page objects and test data.
        // A guest has no account, so we only need a random email for the billing form.
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        BillingInfo billing = DataFactory.randomUsBillingInfo(DataFactory.randomEmail());
        List<Product> expectedProducts = new ArrayList<>();

        ReportLog.step("Precondition + Step 1: Open TA Demo as a guest (not logged in) and go to the Shop page", () -> {
            homePage.open();
            homePage.gotoShop();
        });

        ReportLog.step("Step 2: Select " + NUMBER_OF_ITEMS + " products and click Add to cart for each item", () -> {
            expectedProducts.addAll(shopPage.addDistinctProductsToCart(NUMBER_OF_ITEMS));
            ReportLog.info("Added products: " + expectedProducts);
        });

        ReportLog.step("Step 3: Open the Cart page and proceed to the Checkout page", () -> {
            shopPage.gotoCart();
            cartPage.proceedToCheckout();
        });

        ReportLog.step("Step 4: Leave mandatory fields blank and click PLACE ORDER", () -> {
            // A guest form is empty already; clearing it again makes sure nothing was filled in.
            checkoutPage.clearMandatoryFields();
            checkoutPage.clickPlaceOrder();
        });

        ReportLog.verify("Step 5: Verify error messages are shown for the missing fields", () -> {
            List<String> errorMessages = checkoutPage.getErrorMessages();
            ReportLog.info("Actual error messages: " + errorMessages);
            assertRequiredFieldErrors(errorMessages);
        });

        ReportLog.verify("Step 5: Verify the missing fields are highlighted", () -> {
            List<BillingField> highlightedFields = checkoutPage.getHighlightedFields();
            ReportLog.info("Actual highlighted fields: " + highlightedFields);
            assertHighlightedFields(highlightedFields);
        });

        ReportLog.step("Step 6: Fill in all mandatory fields with valid information and complete the order", () -> {
            ReportLog.info("Guest email: " + billing.getEmail());
            checkoutPage.fillBillingDetails(billing);
            ReportLog.info("Payment method: " + checkoutPage.getSelectedPaymentMethod());
            checkoutPage.placeOrder();
        });

        ReportLog.verify("Step 7: Verify the order confirmation message is displayed", () -> {
            String message = orderReceivedPage.getMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message");
        });

        ReportLog.verify("Step 7: Verify all " + NUMBER_OF_ITEMS + " products are in the placed order", () -> {
            assertSameProducts(orderReceivedPage.getProducts(), expectedProducts, "Order details");
        });

        ReportLog.assertAll();
    }
}
