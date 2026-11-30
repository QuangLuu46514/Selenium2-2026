package testarchitecttraining;

import constant.ViewMode;
import core.report.ReportLog;
import flows.AccountFlow;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Comparator;

import static assertions.ProductAssert.assertPriceOrder;

public class ProductSortTest extends TestBase {
    @Test(description = "TC_04 - Verify users can sort items by price")
    public void TC04() {
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();

        ReportLog.step("Precondition: Register and log in with a valid account", AccountFlow::registerAndAutoLogin);

        ReportLog.step("Navigate to the Shop page", homePage::gotoShop);

        ReportLog.step("Switch to List view", () -> shopPage.switchView(ViewMode.LIST));
        ReportLog.verify("Verify products are displayed in List view", () -> {
            Assert.assertEquals(shopPage.getViewMode(), ViewMode.LIST);
        });

        ReportLog.step("Sort by price from low to high", shopPage::sortByPriceAscending);
        ReportLog.verify("Verify prices are sorted from low to high", () -> {
            assertPriceOrder(shopPage.getDisplayedPrices(), Comparator.naturalOrder(), "low to high");
        });

        ReportLog.step("Sort by price from high to low", shopPage::sortByPriceDescending);
        ReportLog.verify("Verify prices are sorted from high to low", () -> {
            assertPriceOrder(shopPage.getDisplayedPrices(), Comparator.reverseOrder(), "high to low");
        });

        ReportLog.assertAll();
    }
}
