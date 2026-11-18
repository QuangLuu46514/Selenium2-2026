package assertions;

import models.Product;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Soft checks on product lists (mini cart, cart, checkout, order).
 */
public class ProductAssert {
    /**
     * Checks that two product lists hold the same lines: same names, unit prices and quantities.
     *
     * @param where short text for the error message, e.g. "Mini cart"
     */
    public static void assertSameProducts(SoftAssert softAssert, List<Product> actual, List<Product> expected,
                                          String where) {
        softAssert.assertEquals(prepare(actual), prepare(expected), where + ": products (name, price, quantity)");
    }

    /**
     * Returns a copy of the list with lowercase names, sorted by name.
     */
    private static List<Product> prepare(List<Product> products) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            result.add(new Product(product.getName().toLowerCase(), product.getPrice(), product.getQuantity()));
        }
        // Product::name means "use the name of the product" - the list is sorted by that value.
        result.sort(Comparator.comparing(Product::getName));
        return result;
    }
}
