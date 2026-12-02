package testarchitecttraining;

import core.common.constant.TimeoutConstants;
import core.driver.Browser;
import core.element.Element;
import core.element.Locator;
import core.report.ReportLog;
import lombok.extern.slf4j.Slf4j;
import models.BillingInfo;

/**
 * Claude-AI: My Account > Addresses.
 * One page object for both parts:
 * - the address list (Billing address / Shipping address blocks with the "Add" or "Edit" link)
 * - the "Edit billing address" form (opened after clicking that link)
 */
@Slf4j
public class AddressPage extends GeneralPage {
    // ---- Locators ----
    // The column that has the title "Billing address" (the other column is "Shipping address").
    private static final String BILLING_COLUMN = "//div[contains(@class,'woocommerce-Address')][.//h3[normalize-space()='Billing address']]";
    // The Country box is a "select2" dropdown, the same kind as on the Checkout page.
    private static final String DROPDOWN_SELECTED_VALUE_ID = "//span[@id='select2-%s-container']";
    private static final String DROPDOWN_OPTION = "//li[contains(@class,'select2-results__option') and normalize-space()='%s']";

    // ---- Elements: Address list ----
    private final Element editBillingLink = new Element(Locator.xpath(BILLING_COLUMN + "//a[contains(@class,'edit')]"), "Addresses - Billing address Add/Edit link");
    private final Element billingAddressLbl = new Element(Locator.xpath(BILLING_COLUMN + "//address"), "Addresses - Billing address block");
    private final Element successMessage = new Element(Locator.xpath("//div[contains(@class,'woocommerce-message')]"), "Addresses - Success message");

    // ---- Elements: Edit billing address form ----
    private final Element firstNameTxt = new Element(Locator.id("billing_first_name"), "Billing address - First name");
    private final Element lastNameTxt = new Element(Locator.id("billing_last_name"), "Billing address - Last name");
    private final Element streetAddressTxt = new Element(Locator.id("billing_address_1"), "Billing address - Street address");
    private final Element cityTxt = new Element(Locator.id("billing_city"), "Billing address - City");
    private final Element zipCodeTxt = new Element(Locator.id("billing_postcode"), "Billing address - ZIP code");
    private final Element phoneTxt = new Element(Locator.id("billing_phone"), "Billing address - Phone");
    private final Element emailTxt = new Element(Locator.id("billing_email"), "Billing address - Email");
    private final Element stateCbb = new Element(Locator.id("select2-billing_state-container"), "Billing address - State");
    private final Element dropdownSearchBox = new Element(Locator.xpath("//span[contains(@class,'select2-container--open')]"
            + "//input[contains(@class,'select2-search__field')]"), "Dropdown search box");
    private final Element saveAddressBtn = new Element(Locator.xpath("//button[@name='save_address']"), "Billing address - Save address button");

    // ---- Methods: Address list ----

    /**
     * Clicks "Add" (new account) or "Edit" (address already saved) on the Billing address block,
     * then waits for the form.
     */
    public AddressPage clickEditBillingAddress() {
        log.info("Open the Edit billing address form");
        editBillingLink.click();
        firstNameTxt.waitUntilVisible();
        return this;
    }

    /**
     * The text of the Billing address block, one part per line:
     * name / street / city / country. Phone and email are NOT shown here.
     */
    public String getBillingAddressText() {
        return billingAddressLbl.getText();
    }

    /**
     * The green message shown after saving, e.g. "Address changed successfully."
     */
    public String getSuccessMessage() {
        return successMessage.waitUntilVisible().getText();
    }

    // ---- Methods: Edit billing address form ----

    public AddressPage fillBillingAddress(BillingInfo billingInfo) {
        log.info("Fill billing address: {} {}, {}", billingInfo.getFirstName(), billingInfo.getLastName(), billingInfo.getCountry());
        firstNameTxt.type(billingInfo.getFirstName());
        lastNameTxt.type(billingInfo.getLastName());
        // Choose the country BEFORE the address: changing the country rebuilds the address fields.
        selectFromDropdown("billing_country", billingInfo.getCountry());
        streetAddressTxt.type(billingInfo.getStreetAddress());
        cityTxt.type(billingInfo.getCity());
        // The state dropdown depends on the country: US shows it, VN does not.
        if (billingInfo.getState() != null && stateCbb.isDisplayed()) {
            selectFromDropdown("billing_state", billingInfo.getState());
        }
        zipCodeTxt.type(billingInfo.getZipCode());
        phoneTxt.type(billingInfo.getPhoneNumber());
        emailTxt.type(billingInfo.getEmail());
        return this;
    }

    /**
     * Clicks "Save address". The site goes back to the address list and shows a success message.
     */
    public AddressPage saveAddress() {
        log.info("Click Save address");
        saveAddressBtn.click();
        successMessage.waitUntilVisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return this;
    }

    /**
     * Same steps as CheckoutPage.selectFromDropdown():
     * click the dropdown > type the option in the search box > click the option.
     */
    private void selectFromDropdown(String fieldId, String optionText) {
        Element selectedValue = Element.dynamic(DROPDOWN_SELECTED_VALUE_ID, "Dropdown [%s]", fieldId);
        if (selectedValue.getText().equalsIgnoreCase(optionText)) {
            ReportLog.info("Dropdown [" + fieldId + "] already has [" + optionText + "], skip");
            return;
        }
        selectedValue.click();
        dropdownSearchBox.type(optionText);
        Element.dynamic(DROPDOWN_OPTION, "Dropdown option [%s]", optionText).click();
        dropdownSearchBox.waitUntilInvisible();
        // Take the focus away, so the next typing does not go into the dropdown.
        Browser.executeScript("document.activeElement.blur()");
        ReportLog.info("Selected [" + optionText + "] in dropdown [" + fieldId + "]");
    }
}
