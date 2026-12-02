package finalexam;

import constant.Constant;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import org.testng.annotations.Test;
import testarchitecttraining.AddressPage;
import testarchitecttraining.CheckoutPage;
import testarchitecttraining.MyAccountPage;
import testarchitecttraining.ProductListPage;
import testarchitecttraining.TestBase;
import utils.DataFactory;

import java.util.concurrent.atomic.AtomicReference;

import static assertions.AddressAssert.assertAddressBlock;
import static assertions.AddressAssert.assertBillingFormPrefilled;
import static org.testng.Assert.assertEquals;

/**
 * Claude-AI: FINAL EXAM (mock) - Save a billing address in My Account and reuse it at checkout.
 */
public class FinalAddressTest extends TestBase {

    @Test(description = "[FINAL] TC_13 - Verify users can save a billing address and it is filled in at checkout")
    public void TC13() {

        // Claude-AI: define page objects and test data
        MyAccountPage myAccountPage = new MyAccountPage();
        AddressPage addressPage = new AddressPage();
        ProductListPage shopPage = new ProductListPage();
        CheckoutPage checkoutPage = new CheckoutPage();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();

        ReportLog.step("Step 1-2: Navigate to TA Demo and log in (register a new account)", () -> {
            Account account = AccountFlow.registerAndAutoLogin();
            billing.set(DataFactory.randomVnBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 3: Click Addresses in the left navigation", myAccountPage::gotoAddresses);

        ReportLog.step("Step 4: Click Add/Edit on the Billing address", addressPage::clickEditBillingAddress);

        ReportLog.step("Step 5: Fill in the billing address and click Save address", () -> {
            BillingInfo info = billing.get();
            ReportLog.info("Billing address: " + info.getFirstName() + " " + info.getLastName() + ", "
                    + info.getStreetAddress() + ", " + info.getCity() + ", " + info.getCountry());
            addressPage.fillBillingAddress(info);
            addressPage.saveAddress();
        });

        ReportLog.verify("Step 6: Verify the message 'Address changed successfully.'", () -> {
            String message = addressPage.getSuccessMessage();
            ReportLog.info("Actual message: " + message);
            assertEquals(message, Constant.ADDRESS_CHANGED_MESSAGE, "Save address message");
        });

        ReportLog.verify("Step 7: Verify the Billing address block shows the saved address", () -> {
            assertAddressBlock(addressPage.getBillingAddressText(), billing.get());
        });

        ReportLog.step("Step 8: Add a product to cart and go to Checkout", () -> {
            addressPage.gotoShop();
            shopPage.addProductToCart(1);
            shopPage.clickMiniCartCheckout();
        });

        ReportLog.verify("Step 9: Verify the billing form is filled with the saved address", () -> {
            assertBillingFormPrefilled(checkoutPage.getFilledBillingInfo(), billing.get());
        });

        ReportLog.assertAll();
    }
}
