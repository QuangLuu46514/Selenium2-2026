package assertions;

import core.report.ReportLog;
import models.BillingInfo;
import org.testng.asserts.SoftAssert;

import java.util.List;

/**
 * Claude-AI: Checks on the billing address saved in My Account.
 */
public class AddressAssert {

    /**
     * The address block on My Account > Addresses shows: name, street, city and country.
     * (Phone and email are NOT shown there, so they are not checked.)
     */
    public static void assertAddressBlock(String actualAddress, BillingInfo expected) {
        List<String> expectedParts = List.of(
                expected.getFirstName() + " " + expected.getLastName(),
                expected.getStreetAddress(),
                expected.getCity(),
                expected.getCountry());
        ReportLog.info("Actual address block: " + actualAddress.replace("\n", " | "));
        ReportLog.info("Expected parts: " + expectedParts);

        SoftAssert softAssert = new SoftAssert();
        for (String part : expectedParts) {
            softAssert.assertTrue(actualAddress.toLowerCase().contains(part.toLowerCase()),
                    "Address block should contain '" + part + "' but was: " + actualAddress);
        }
        softAssert.assertAll();
    }

    /**
     * The billing form on the Checkout page must be filled with the saved address.
     */
    public static void assertBillingFormPrefilled(BillingInfo actual, BillingInfo expected) {
        ReportLog.info("Checkout billing form: " + actual.getFirstName() + " " + actual.getLastName() + ", "
                + actual.getStreetAddress() + ", " + actual.getCity() + ", " + actual.getCountry());

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actual.getFirstName(), expected.getFirstName(), "Checkout - First name");
        softAssert.assertEquals(actual.getLastName(), expected.getLastName(), "Checkout - Last name");
        // contains(): the dropdown text may have extra characters around the country name.
        softAssert.assertTrue(actual.getCountry().contains(expected.getCountry()),
                "Checkout - Country should be '" + expected.getCountry() + "' but was: " + actual.getCountry());
        softAssert.assertEquals(actual.getStreetAddress(), expected.getStreetAddress(), "Checkout - Street address");
        softAssert.assertEquals(actual.getCity(), expected.getCity(), "Checkout - City");
        softAssert.assertEquals(actual.getZipCode(), expected.getZipCode(), "Checkout - ZIP code");
        softAssert.assertEquals(actual.getPhoneNumber(), expected.getPhoneNumber(), "Checkout - Phone");
        softAssert.assertEquals(actual.getEmail(), expected.getEmail(), "Checkout - Email");
        softAssert.assertAll();
    }
}
