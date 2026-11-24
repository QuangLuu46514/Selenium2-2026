package assertions;

import models.BillingInfo;
import org.testng.asserts.SoftAssert;

import java.util.List;

/**
 * Check on a placed Order.
 */
public class OrderAssert {
    /**
     * Check that the billing address block of the order shows the data entered at checkout page.
     */
    public static void assertBillingAddress(SoftAssert softAssert, String actualAddress, BillingInfo expected) {
        List<String> expectedPart = List.of(expected.getFirstName() + " " + expected.getLastName(),
                expected.getStreetAddress(),
                expected.getCity(),
                expected.getCountry(),
                expected.getPhoneNumber(),
                expected.getEmail());
        for (String part : expectedPart) {
            softAssert.assertTrue(actualAddress.toLowerCase().contains(part.toLowerCase()),
                    "Billing address should contain '" + part + "' but was: " + actualAddress);
        }
    }
}
