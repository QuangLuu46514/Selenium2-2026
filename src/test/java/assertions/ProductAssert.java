package assertions;

import core.report.ReportLog;
import models.Product;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Checks on product lists (mini cart, cart, checkout, order).
 */
public class ProductAssert {
    public static void assertPriceOrder(List<BigDecimal> prices, Comparator<BigDecimal> order, String direction) {
        Assert.assertTrue(prices.size() >= 2, "Expected at least two products to verify price order");
        List<BigDecimal> expected = prices.stream().sorted(order).toList();
        Assert.assertEquals(prices, expected, "Product prices should be sorted " + direction);
    }

    /**
     * Checks that two product lists hold the same lines: same names, unit prices and quantities.
     *
     * @param where short text for the error message, e.g. "Mini cart"
     */
    public static void assertSameProducts(SoftAssert softAssert, List<Product> actual, List<Product> expected,
                                          String where) {
        ReportLog.info(where + " - actual products: " + actual);
        softAssert.assertEquals(prepare(actual), prepare(expected), where + ": products (name, price, quantity)");
    }

    /**
     * Hard-assert version, for steps that only compare product lists
     */
    public static void assertSameProducts(List<Product> actual, List<Product> expected, String where) {
        ReportLog.info(where + " - actual products: " + actual);
        Assert.assertEquals(prepare(actual), prepare(expected), where + ": products (name, price, quantity)");
    }

    /**
     * Returns a copy of the list with lowercase names, sorted by name.
     */
    private static List<Product> prepare(List<Product> products) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            result.add(new Product(product.getName().toLowerCase(), product.getPrice(), product.getQuantity()));
        }
        // Product::getName means "use the name of the product" - the list is sorted by that value.
        result.sort(Comparator.comparing(Product::getName));
        return result;
    }
}
