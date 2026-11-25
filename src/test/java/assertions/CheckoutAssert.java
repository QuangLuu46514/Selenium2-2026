package assertions;

import constant.BillingField;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Checks on Checkout Page.
 */
public class CheckoutAssert {
    /**
     * Checks that every mandatory field has its error message.
     */
    public static void assertRequiredFieldErrors(List<String> errorMessages) {
        List<String> expectedMessages = new ArrayList<>();
        for (BillingField field : BillingField.values()) {
            expectedMessages.add("Billing " + field.getLabel() + " is a required field.");
        }
        assertEquals(errorMessages, expectedMessages, "Expected error messages: " + expectedMessages +
                " but found: " + errorMessages);

    }

    /**
     * Checks that every mandatory fields are highlighted.
     */
    public static void assertHighlightedFields(List<BillingField> highlightedField) {
        assertEquals(highlightedField, List.of(BillingField.values()), "Expected highlighted fields: " + List.of(BillingField.values()) +
                " but found: " + highlightedField);
    }
}
