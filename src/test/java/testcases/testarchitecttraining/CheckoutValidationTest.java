package testarchitecttraining;

import constant.BillingField;
import constant.MainMenu;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import org.testng.annotations.Test;

import java.util.List;

import static assertions.CheckoutAssert.assertHighlightedFields;
import static assertions.CheckoutAssert.assertRequiredFieldErrors;

/**
 * TC list: TC07
 */
public class CheckoutValidationTest extends TestBase {

    @Test(description = "TC_07 - Ensure proper error handling when mandatory fields are blank")
    public void TC07() {
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        CheckoutPage checkoutPage = new CheckoutPage();

        ReportLog.step("Precondition: Add item and go to checkout page", () -> {
            Account account = AccountFlow.registerAndAutoLogin();
            ReportLog.info("Go to Shop page");
            homePage.gotoMenu(MainMenu.SHOP);
            ReportLog.info("Add an item to cart");
            shopPage.addRandomProductToCart();
            ReportLog.info("Go to Checkout page");
            shopPage.clickMiniCartCheckout();
        });

        ReportLog.step("Step 1: Clear mandatory fields (address, payment info)", checkoutPage::clearMandatoryFields);

        ReportLog.step("Step 2- Click 'Confirm Order'", checkoutPage::clickPlaceOrder);

        ReportLog.verify("Step 3: Verify error messages are shown for missing fields", () -> {
            List<String> errorMessages = checkoutPage.getErrorMessages();
            ReportLog.info("Actual error messages: " + errorMessages);
            assertRequiredFieldErrors(errorMessages);
        });

        ReportLog.verify("Step 3 VP: Verify missing fields are highlighted", () -> {
            List<BillingField> actualHighlightedFields = checkoutPage.getHighlightedFields();
            ReportLog.info("Actual highlighted fields: " + actualHighlightedFields);
            assertHighlightedFields(actualHighlightedFields);
        });

        ReportLog.assertAll();
    }
}
