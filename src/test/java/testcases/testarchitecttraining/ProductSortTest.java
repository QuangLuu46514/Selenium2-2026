package testarchitecttraining;

import constant.ViewMode;
import core.report.ReportLog;
import flows.AccountFlow;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public class ProductSortTest extends TestBase {
    @Test(description = "TC_04 - Verify users can sort items by price")
    public void TC04() {
        ReportLog.step("Precondition: Register and log in with a valid account", () -> {
            AccountFlow.registerAndAutoLogin();
        });

        ReportLog.info("Navigate to the Shop page");
        ProductListPage shop = new HomePage().gotoShop();

        ReportLog.step("Switch to List view", () -> {
            shop.switchView(ViewMode.LIST);
            Assert.assertEquals(shop.getViewMode(), ViewMode.LIST);
        });

        ReportLog.step("Sort by price from low to high and verify the product order", () -> {
            shop.sortByPriceAscending();
            assertPriceOrder(shop.getDisplayedPrices(), Comparator.naturalOrder(), "low to high");
        });

        ReportLog.step("Sort by price from high to low and verify the product order", () -> {
            shop.sortByPriceDescending();
            assertPriceOrder(shop.getDisplayedPrices(), Comparator.reverseOrder(), "high to low");
        });
    }

    private void assertPriceOrder(List<BigDecimal> prices, Comparator<BigDecimal> order, String direction) {
        Assert.assertTrue(prices.size() >= 2, "Expected at least two products to verify price order");
        List<BigDecimal> expected = prices.stream().sorted(order).toList();
        Assert.assertEquals(prices, expected, "Product prices should be sorted " + direction);
    }
}
