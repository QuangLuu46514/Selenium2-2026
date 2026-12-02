package testarchitecttraining;

import constant.BillingField;
import constant.Constant;
import constant.PaymentMethod;
import core.common.constant.TimeoutConstants;
import core.driver.Browser;
import core.element.Element;
import core.element.Locator;
import core.report.ReportLog;
import lombok.extern.slf4j.Slf4j;
import models.BillingInfo;
import models.Product;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;


/**
 * The checkout page: billing details, your order, payment methods, place order.
 */
@Slf4j
public class CheckoutPage extends GeneralPage {
    // ---- Locators ----
    private static final String ORDER_ROWS = "//table[contains(@class,'woocommerce-checkout-review-order-table')]//tr[contains(@class,'cart_item')]";
    private static final String ORDER_ROW = "(" + ORDER_ROWS + ")[%s]";
    private static final String ROW_NAME = ORDER_ROW + "//td[contains(@class,'product-name')]";
    private static final String ROW_QUANTITY = ORDER_ROW + "//strong[contains(@class,'product-quantity')]";
    private static final String ROW_TOTAL = ORDER_ROW + "//td[contains(@class,'product-total')]";
    private static final String ERROR_MESSAGES = "//ul[@class='woocommerce-error']/li";
    private static final String ERROR_MESSAGE = "(" + ERROR_MESSAGES + ")[%s]";
    private static final String FIELD_ROW = "//p[@id='%s_field']";
    private static final String DROPDOWN_SELECTED_VALUE_ID = "//span[@id='select2-%s-container']";
    private static final String DROPDOWN_OPTION = "//li[contains(@class,'select2-results__option') and normalize-space()='%s']";

    // ---- Elements ----
    private final Element loadingOverlay = new Element(Locator.xpath("//div[contains(@class,'blockUI') and contains(@class,'blockOverlay')]"), "Loading overlay on Your order block");
    private final Element orderRows = new Element(Locator.xpath(ORDER_ROWS), "Your order rows");
    private final Element firstNameTxt = new Element(Locator.id("billing_first_name"), "Billing - First name");
    private final Element lastNameTxt = new Element(Locator.id("billing_last_name"), "Billing - Last name");
    private final Element streetAddressTxt = new Element(Locator.id("billing_address_1"), "Billing - Street address");
    private final Element cityTxt = new Element(Locator.id("billing_city"), "Billing - City");
    private final Element zipCodeTxt = new Element(Locator.id("billing_postcode"), "Billing - ZIP code");
    private final Element phoneTxt = new Element(Locator.id("billing_phone"), "Billing - Phone");
    private final Element emailTxt = new Element(Locator.id("billing_email"), "Billing - Email");
    private final Element stateCbb = new Element(Locator.id("select2-billing_state-container"), "Billing - State");
    private final Element placeOrderButton = new Element(Locator.id("place_order"), "Place order button");
    private final Element errorMessages = new Element(Locator.xpath(ERROR_MESSAGES), "Checkout error messages");
    private final Element dropdownSearchBox = new Element(Locator.xpath("//span[contains(@class,'select2-container--open')]"
            + "//input[contains(@class,'select2-search__field')]"),
            "Dropdown search box");

    // ---- Methods ----

    public void waitForOrderReviewUpdated() {
        loadingOverlay.isDisplayed(Constant.LOADER_APPEAR_TIMEOUT);
        loadingOverlay.waitUntilInvisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
    }

    public int getProductCount() {
        log.info("Get total Products on Your Order block - Order Summary");
        waitForOrderReviewUpdated();
        return orderRows.count();
    }

    public List<Product> getProducts() {
        List<Product> products = new ArrayList<>();
        for (int row = 1; row <= getProductCount(); row++) {
            String nameAndQuantity = Element.dynamic(ROW_NAME, "Your order name of row %s", row).getText();
            String quantityText = Element.dynamic(ROW_QUANTITY, "Your order quantity of row %s", row).getText();
            String lineTotalText = Element.dynamic(ROW_TOTAL, "Your order total of row %s", row).getText();
            BigDecimal lineTotal = PriceUtils.parse(lineTotalText);
            // Cut the quantity part off the name cell to keep only the name.
            String name = nameAndQuantity.replace(quantityText, "").replace('\u00a0', ' ').trim();
            int quantity = PriceUtils.parseQuantity(quantityText);
            // The cell shows the total of the line, so: unit price = line total / quantity
            BigDecimal price = lineTotal.divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
            products.add(new Product(name, price, quantity));
        }
        return products;
    }

    public CheckoutPage fillBillingDetails(BillingInfo billingInfo) {
        firstNameTxt.type(billingInfo.getFirstName());
        lastNameTxt.type(billingInfo.getLastName());
        selectFromDropdown("billing_country", billingInfo.getCountry());
        waitForOrderReviewUpdated();
        streetAddressTxt.type(billingInfo.getStreetAddress());
        cityTxt.type(billingInfo.getCity());
        // The state dropdown depends on the country: US shows it, VN does not.
        if (billingInfo.getState() != null && stateCbb.isDisplayed()) {
            selectFromDropdown("billing_state", billingInfo.getState());
            waitForOrderReviewUpdated();
        }
        zipCodeTxt.type(billingInfo.getZipCode());
        phoneTxt.type(billingInfo.getPhoneNumber());
        emailTxt.type(billingInfo.getEmail());
        waitForOrderReviewUpdated();
        return this;
    }

    public void selectFromDropdown(String fieldId, String optionText) {
        Element selectedValue = Element.dynamic(DROPDOWN_SELECTED_VALUE_ID, "Dropdown [%s]", fieldId);
        if (selectedValue.getText().equalsIgnoreCase(optionText)) {
            ReportLog.info("Dropdown [" + fieldId + "] already has [" + optionText + " ], skip");
            return; //already selected - changing the country again would only reload the form
        }
        selectedValue.click();
        dropdownSearchBox.type(optionText);
        Element.dynamic(DROPDOWN_OPTION, "Dropdown option [%s]", optionText).click();
        dropdownSearchBox.waitUntilInvisible();
        // On Firefox, the text typed into the next field went into the dropdown instead.
        // Then take the focus away.
        Browser.executeScript("document.activeElement.blur()");
        ReportLog.info("Selected [" + optionText + "] in dropdown [" + fieldId + "]");
    }

    public CheckoutPage clickPlaceOrder() {
        log.info("Click Place order button");
        waitForOrderReviewUpdated();
        placeOrderButton.scrollIntoView().click();
        return this;
    }

    public OrderReceivedPage placeOrder() {
        clickPlaceOrder();
        return new OrderReceivedPage().waitUntilLoaded();
    }

    public CheckoutPage selectPaymentMethod(PaymentMethod method) {
        waitForOrderReviewUpdated();
        Element methodLbl = new Element(Locator.xpath("//label[@for='payment_method_" + method.getId() + "']"),
                "Payment method [" + method + "]");
        methodLbl.scrollIntoView().click();
        return this;
    }

    /**
     * Empties every mandatory text fields.
     */
    public CheckoutPage clearMandatoryFields() {
        log.info("Clear all mandatory billing fields");
        for (BillingField field : BillingField.values()) {
            Element fieldTxt = new Element(Locator.id(field.getId()), "Billing - " + field.getLabel());
            fieldTxt.waitUntilVisible().type("");
        }
        waitForOrderReviewUpdated();
        return this;
    }

    /**
     * Get every message in the red error box above the billing form.
     */
    public List<String> getErrorMessages() {
        waitForOrderReviewUpdated();
        errorMessages.waitUntilVisible();
        List<String> messages = new ArrayList<>();
        for (int row = 1; row <= errorMessages.count(); row++) {
            messages.add(Element.dynamic(ERROR_MESSAGE, "Error message %s", row).getText());
        }
        return messages;
    }

    /**
     * A field is highlighted (has red border) when its row has the class "woocommerce-invalid-required-field".
     */
    public boolean isFieldHighlighted(BillingField field) {
        String cssClass = Element.dynamic(FIELD_ROW, "Row of field %s", field.getId()).getAttribute("class");
        return cssClass.contains("woocommerce-invalid-required-field");
    }

    /**
     * Get all billing fields that are highlighted.
     */
    public List<BillingField> getHighlightedFields() {
        List<BillingField> highlightedField = new ArrayList<>();
        for (BillingField field : BillingField.values()) {
            if (isFieldHighlighted(field)) {
                highlightedField.add(field);
            }
        }
        return highlightedField;
    }

    private Element paymentRadio(PaymentMethod method) {
        return new Element(Locator.id("payment_method_" + method.getId()), "Payment radio [" + method + "]");
    }

    public PaymentMethod getSelectedPaymentMethod() {
        waitForOrderReviewUpdated();
        for (PaymentMethod method : PaymentMethod.values()) {
            if (paymentRadio(method).isSelected()) {
                return method;
            }
        }
        throw new IllegalStateException("No payment method is selected");
    }

    // ---- Claude-AI: Final exam mock (TC13) ----

    /**
     * Claude-AI: Reads what is already filled in the billing form.
     * getDomProperty("value") returns the CURRENT value of an input box (what the user sees).
     * State is not read (null) because the final tests use Vietnam, which has no state field.
     */
    public BillingInfo getFilledBillingInfo() {
        log.info("Get the values already filled in the billing form");
        waitForOrderReviewUpdated();
        String country = Element.dynamic(DROPDOWN_SELECTED_VALUE_ID, "Dropdown [%s]", "billing_country").getText();
        return new BillingInfo(
                firstNameTxt.getDomProperty("value"),
                lastNameTxt.getDomProperty("value"),
                country,
                streetAddressTxt.getDomProperty("value"),
                cityTxt.getDomProperty("value"),
                null,
                zipCodeTxt.getDomProperty("value"),
                phoneTxt.getDomProperty("value"),
                emailTxt.getDomProperty("value"));
    }
}
