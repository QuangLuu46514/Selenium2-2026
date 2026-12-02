package assertions;

import constant.Constant;
import core.report.ReportLog;
import models.BillingInfo;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.List;

/**
 * Check on a placed Order.
 */
public class OrderAssert {
    /**
     * Check that the billing address block of the order shows the data entered at checkout page.
     */
    public static void assertBillingAddress(SoftAssert softAssert, String actualAddress, BillingInfo expected) {
        List<String> expectedPart = new ArrayList<>(List.of(expected.getFirstName() + " " + expected.getLastName(),
                expected.getStreetAddress(),
                expected.getCity(),
                expected.getPhoneNumber(),
                expected.getEmail()));
        // The site does not print the country when it is the shop's own country (US)
        if (!expected.getCountry().equals(Constant.STORE_COUNTRY)) {
            expectedPart.add(expected.getCountry());
        }
        ReportLog.info("Expected billing address parts: " + expectedPart);
        for (String part : expectedPart) {
            softAssert.assertTrue(actualAddress.toLowerCase().contains(part.toLowerCase()),
                    "Billing address should contain '" + part + "' but was: " + actualAddress);
        }
    }
}
