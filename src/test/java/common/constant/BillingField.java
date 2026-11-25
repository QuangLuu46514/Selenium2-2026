package constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BillingField {
    FIRST_NAME("billing_first_name", "First name"),
    LAST_NAME("billing_last_name", "Last name"),
    STREET_ADDRESS("billing_address_1", "Street address"),
    CITY("billing_city", "Town / City"),
    ZIP_CODE("billing_postcode", "ZIP Code"),
    PHONE("billing_phone", "Phone"),
    EMAIL("billing_email", "Email address");

    private final String id;
    private final String label;

    /**
     * Show the label (e.g. "First name") instead of the enum name (e.g. FIRST_NAME)
     * when a field is printed in the report or in an assertion message.
     */
    @Override
    public String toString() {
        return label;
    }
}
