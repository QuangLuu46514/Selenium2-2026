package assertions;

import constant.Constant;
import core.report.ReportLog;
import models.BillingInfo;
import models.OrderInfo;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Check on a placed Order.
 */
public class OrderAssert {
    public static void assertOrderHistoryDetails(String actualDate, BigDecimal actualTotal, OrderInfo expected) {
        String number = expected.getNumber();
        ReportLog.info("Order #" + number + " date: actual " + actualDate + ", expected " + expected.getDate());
        ReportLog.info("Order #" + number + " total: actual " + actualTotal + ", expected " + expected.getTotal());

        SoftAssert checks = new SoftAssert();
        checks.assertEquals(actualDate.toLowerCase(Locale.ROOT),
                expected.getDate().toLowerCase(Locale.ROOT), "Date for order #" + number);
        checks.assertEquals(actualTotal, expected.getTotal(), "Total for order #" + number);
        checks.assertAll();
    }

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
