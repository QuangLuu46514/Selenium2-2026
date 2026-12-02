package assertions;

import core.report.ReportLog;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.util.List;

/**
 * Claude-AI: Checks on search results.
 */
public class SearchAssert {

    /**
     * Every product name must contain the keyword (upper/lower case does not matter).
     * SoftAssert checks ALL names first, then reports every wrong name at once.
     */
    public static void assertAllNamesContain(List<String> productNames, String keyword) {
        ReportLog.info("Products found for '" + keyword + "': " + productNames);
        Assert.assertFalse(productNames.isEmpty(), "Search should return at least one product for '" + keyword + "'");

        SoftAssert softAssert = new SoftAssert();
        for (String name : productNames) {
            softAssert.assertTrue(name.toLowerCase().contains(keyword.toLowerCase()),
                    "Product '" + name + "' should contain the keyword '" + keyword + "'");
        }
        softAssert.assertAll();
    }
}
