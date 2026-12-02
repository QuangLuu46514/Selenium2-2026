package finalexam;

import constant.Constant;
import core.report.ReportLog;
import org.testng.annotations.Test;
import testarchitecttraining.HomePage;
import testarchitecttraining.SearchResultPage;
import testarchitecttraining.TestBase;

import static assertions.SearchAssert.assertAllNamesContain;
import static org.testng.Assert.assertEquals;

/**
 * Claude-AI: FINAL EXAM (mock) - Search products by keyword.
 */
public class FinalSearchTest extends TestBase {
    private static final String KEYWORD = "Beats";
    private static final String KEYWORD_NOT_FOUND = "xyz123";

    @Test(description = "[FINAL] TC_12 - Verify users can search products by keyword")
    public void TC12() {

        // Claude-AI: define page objects
        HomePage homePage = new HomePage();
        SearchResultPage searchResultPage = new SearchResultPage();

        ReportLog.step("Step 1: Open the TA Demo home page", homePage::open);

        ReportLog.step("Step 2: Search with keyword '" + KEYWORD + "'", () -> {
            homePage.searchProduct(KEYWORD);
        });

        ReportLog.verify("Step 3: Verify every product in the result contains '" + KEYWORD + "'", () -> {
            assertAllNamesContain(searchResultPage.getProductNames(), KEYWORD);
        });

        ReportLog.step("Step 4: Search with a keyword that does not exist: '" + KEYWORD_NOT_FOUND + "'", () -> {
            searchResultPage.searchProduct(KEYWORD_NOT_FOUND);
        });

        ReportLog.verify("Step 5: Verify the 'No products were found' message", () -> {
            String title = searchResultPage.getNoProductsFoundTitle();
            ReportLog.info("Actual title: " + title);
            // The site shows the title in UPPER CASE, so compare in lower case.
            assertEquals(title.toLowerCase(), Constant.NO_PRODUCTS_FOUND_MESSAGE.toLowerCase(), "No result title");
        });

        ReportLog.assertAll();
    }
}
