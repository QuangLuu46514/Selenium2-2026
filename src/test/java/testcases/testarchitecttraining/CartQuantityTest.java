package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Product;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.ProductAssert.assertSameProducts;

public class CartQuantityTest extends TestBase {
    @Test(description = "TC_09 - Verify users can update quantity of product in cart")
    public void TC09() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        AtomicReference<Product> selectedProduct = new AtomicReference<>();

        ReportLog.step("Step 1-2: Prepare a logged-in account", () -> {
            ReportLog.info("Step 1: Open the TestArchitect demo site");
            ReportLog.info("Step 2: Register a test account and log in");
            AccountFlow.registerAndAutoLogin();
        });

        ReportLog.step("Step 3-5: Add a product and open the cart", () -> {
            ReportLog.info("Step 3: Open the Shop");
            myAccountPage.gotoShop();
            ReportLog.info("Step 4: Add the first product to the cart");
            selectedProduct.set(shopPage.addProductToCart(1));
            ReportLog.info("Step 5: Open the shopping cart");
            shopPage.gotoCart();
        });
        verifyQuantityAndSubtotal(6, cartPage, selectedProduct.get(), 1);

        ReportLog.step("Step 7: Increase the quantity", () -> {
            ReportLog.info("Step 7: Click Plus on the cart item");
            cartPage.increaseQuantity(1);
        });
        verifyQuantityAndSubtotal(8, cartPage, selectedProduct.get(), 2);

        ReportLog.step("Step 9-10: Set and save quantity 4", () -> {
            ReportLog.info("Step 9: Enter 4 in the quantity field");
            cartPage.enterQuantity(1, 4);
            ReportLog.info("Step 10: Click Update Cart");
            cartPage.updateCart();
        });
        verifyQuantityAndSubtotal(11, cartPage, selectedProduct.get(), 4);

        ReportLog.step("Step 12: Decrease the quantity", () -> {
            ReportLog.info("Step 12: Click Minus on the cart item");
            cartPage.decreaseQuantity(1);
        });
        verifyQuantityAndSubtotal(13, cartPage, selectedProduct.get(), 3);

        ReportLog.assertAll();
    }

    private void verifyQuantityAndSubtotal(int step, CartPage cartPage, Product product, int quantity) {
        String label = "Step " + step;
        ReportLog.verify(label + ": Verify quantity and subtotal", () -> {
            ReportLog.info(label + ": Verify quantity " + quantity + " and the product subtotal");
            Product expected = new Product(product.getName(), product.getPrice(), quantity);
            BigDecimal expectedSubtotal = PriceUtils.totalOf(List.of(expected));
            BigDecimal actualSubtotal = cartPage.waitForSubtotal(1, expectedSubtotal);
            ReportLog.info("Product subtotal: actual " + actualSubtotal + ", expected " + expectedSubtotal);

            SoftAssert checks = new SoftAssert();
            assertSameProducts(checks, cartPage.getProducts(), List.of(expected), "Cart");
            checks.assertEquals(actualSubtotal, expectedSubtotal, "Product subtotal");
            checks.assertAll();
        });
    }
}
