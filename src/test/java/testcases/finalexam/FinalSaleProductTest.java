package finalexam;

import core.report.ReportLog;
import models.SaleProduct;
import org.testng.annotations.Test;
import testarchitecttraining.HomePage;
import testarchitecttraining.ProductListPage;
import testarchitecttraining.TestBase;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.SaleAssert.assertSalePricesLowerThanOldPrices;
import static org.testng.Assert.assertFalse;

/**
 * Claude-AI: FINAL EXAM (mock) - Sale products show a sale price lower than the old price.
 * (Replaces the "Offers page" idea: the Offers menu opens the Electronic Components category,
 * not a page with only sale products.)
 */
public class FinalSaleProductTest extends TestBase {

    @Test(description = "[FINAL] TC_15 - Verify sale products show a sale price lower than the old price")
    public void TC15() {

        // Claude-AI: define page objects and test data
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        AtomicReference<List<SaleProduct>> saleProducts = new AtomicReference<>();

        ReportLog.step("Step 1-2: Open the TA Demo home page and go to Shop", () -> {
            homePage.open();
            homePage.gotoShop();
        });

        ReportLog.step("Step 3: Find all products with the SALE badge", () -> {
            saleProducts.set(shopPage.getSaleProducts());
            ReportLog.info("Sale products: " + saleProducts.get());
        });

        ReportLog.verify("Step 4: Verify the Shop page has at least one sale product", () -> {
            assertFalse(saleProducts.get().isEmpty(), "The Shop page should have at least one product on sale");
        });

        ReportLog.verify("Step 5: Verify every sale product has a sale price lower than the old price", () -> {
            assertSalePricesLowerThanOldPrices(saleProducts.get());
        });

        ReportLog.assertAll();
    }
}
