package finalexam;

import core.report.ReportLog;
import models.Product;
import org.testng.annotations.Test;
import testarchitecttraining.HomePage;
import testarchitecttraining.ProductDetailPage;
import testarchitecttraining.ProductListPage;
import testarchitecttraining.TestBase;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

/**
 * Claude-AI: FINAL EXAM (mock) - Add a product with quantity from the Product detail page.
 * (Replaces the Quick View idea: Quick View shows "Error with ajax" on the demo site.)
 */
public class FinalProductDetailTest extends TestBase {
    private static final int PRODUCT_POSITION = 1;
    private static final int QUANTITY = 2;

    @Test(description = "[FINAL] TC_14 - Verify users can add a product with quantity from the product detail page")
    public void TC14() {

        // Claude-AI: define page objects and test data
        HomePage homePage = new HomePage();
        ProductListPage shopPage = new ProductListPage();
        ProductDetailPage detailPage = new ProductDetailPage();
        AtomicReference<Product> cardProduct = new AtomicReference<>();

        ReportLog.step("Step 1-2: Open the TA Demo home page and go to Shop (as a guest)", () -> {
            homePage.open();
            homePage.gotoShop();
        });

        ReportLog.step("Step 3: Read name and price of product #" + PRODUCT_POSITION + ", then open its detail page", () -> {
            Product product = new Product(shopPage.getProductName(PRODUCT_POSITION), shopPage.getProductPrice(PRODUCT_POSITION), 1);
            cardProduct.set(product);
            ReportLog.info("Product on the list: " + product);
            shopPage.openProductDetails(PRODUCT_POSITION);
        });

        ReportLog.verify("Step 4: Verify name and price on the detail page match the product list", () -> {
            String actualName = detailPage.getProductName();
            BigDecimal actualPrice = detailPage.getProductPrice();
            ReportLog.info("Detail page: name " + actualName + ", price " + actualPrice);
            assertEquals(actualName, cardProduct.get().getName(), "Product name on detail page");
            assertEquals(actualPrice, cardProduct.get().getPrice(), "Product price on detail page");
        });

        ReportLog.step("Step 5-6: Enter quantity " + QUANTITY + " and click Add to cart", () -> {
            detailPage.enterQuantity(QUANTITY);
            detailPage.addToCart();
        });

        ReportLog.verify("Step 7: Verify the mini cart has the product with quantity " + QUANTITY, () -> {
            Product expected = new Product(cardProduct.get().getName(), cardProduct.get().getPrice(), QUANTITY);
            assertSameProducts(detailPage.getMiniCartProducts(), List.of(expected), "Mini cart");
        });

        ReportLog.verify("Step 8: Verify the mini cart subtotal = price x " + QUANTITY, () -> {
            BigDecimal expectedSubtotal = cardProduct.get().getPrice().multiply(BigDecimal.valueOf(QUANTITY));
            BigDecimal actualSubtotal = detailPage.getMiniCartSubtotal();
            ReportLog.info("Mini cart subtotal: actual " + actualSubtotal + ", expected " + expectedSubtotal);
            assertEquals(actualSubtotal, expectedSubtotal, "Mini cart subtotal");
        });

        ReportLog.assertAll();
    }
}
