package assertions;

import core.report.ReportLog;
import models.Product;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.List;

import static assertions.ProductAssert.assertSameProducts;

public class CartAssert {
    public static void assertQuantityAndSubtotal(List<Product> actualProducts, Product product, int quantity,
                                                 BigDecimal actualSubtotal, BigDecimal expectedSubtotal) {
        Product expected = new Product(product.getName(), product.getPrice(), quantity);
        ReportLog.info("Product subtotal: actual " + actualSubtotal + ", expected " + expectedSubtotal);

        SoftAssert checks = new SoftAssert();
        assertSameProducts(checks, actualProducts, List.of(expected), "Cart");
        checks.assertEquals(actualSubtotal, expectedSubtotal, "Product subtotal");
        checks.assertAll();
    }
}
