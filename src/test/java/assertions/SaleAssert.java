package assertions;

import core.report.ReportLog;
import models.SaleProduct;
import org.testng.asserts.SoftAssert;

import java.util.List;

/**
 * Claude-AI: Checks on products with the "Sale" badge.
 */
public class SaleAssert {

    /**
     * For every sale product: sale price < old price.
     * BigDecimal cannot use "<", so we use compareTo():
     * a.compareTo(b) < 0 means a is smaller than b.
     */
    public static void assertSalePricesLowerThanOldPrices(List<SaleProduct> saleProducts) {
        SoftAssert softAssert = new SoftAssert();
        for (SaleProduct product : saleProducts) {
            ReportLog.info(product.getName() + ": old price " + product.getOldPrice() + ", sale price " + product.getSalePrice());
            softAssert.assertTrue(product.getSalePrice().compareTo(product.getOldPrice()) < 0,
                    "Sale price of '" + product.getName() + "' should be lower than the old price. Old: "
                            + product.getOldPrice() + ", sale: " + product.getSalePrice());
        }
        softAssert.assertAll();
    }
}
