package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Product;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.CartAssert.assertQuantityAndSubtotal;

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
        ReportLog.verify("Step 6: Verify quantity and subtotal", () -> {
            ReportLog.info("Step 6: Verify quantity 1 and the product subtotal");
            Product product = selectedProduct.get();
            BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(1));
            BigDecimal actualSubtotal = cartPage.waitForSubtotal(1, expectedSubtotal);
            assertQuantityAndSubtotal(cartPage.getProducts(), product, 1, actualSubtotal, expectedSubtotal);
        });

        ReportLog.step("Step 7: Increase the quantity", () -> {
            ReportLog.info("Step 7: Click Plus on the cart item");
            cartPage.increaseQuantity(1);
        });
        ReportLog.verify("Step 8: Verify quantity and subtotal", () -> {
            ReportLog.info("Step 8: Verify quantity 2 and the product subtotal");
            Product product = selectedProduct.get();
            BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(2));
            BigDecimal actualSubtotal = cartPage.waitForSubtotal(1, expectedSubtotal);
            assertQuantityAndSubtotal(cartPage.getProducts(), product, 2, actualSubtotal, expectedSubtotal);
        });

        ReportLog.step("Step 9-10: Set and save quantity 4", () -> {
            ReportLog.info("Step 9: Enter 4 in the quantity field");
            cartPage.enterQuantity(1, 4);
            ReportLog.info("Step 10: Click Update Cart");
            cartPage.updateCart();
        });
        ReportLog.verify("Step 11: Verify quantity and subtotal", () -> {
            ReportLog.info("Step 11: Verify quantity 4 and the product subtotal");
            Product product = selectedProduct.get();
            BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(4));
            BigDecimal actualSubtotal = cartPage.waitForSubtotal(1, expectedSubtotal);
            assertQuantityAndSubtotal(cartPage.getProducts(), product, 4, actualSubtotal, expectedSubtotal);
        });

        ReportLog.step("Step 12: Decrease the quantity", () -> {
            ReportLog.info("Step 12: Click Minus on the cart item");
            cartPage.decreaseQuantity(1);
        });
        ReportLog.verify("Step 13: Verify quantity and subtotal", () -> {
            ReportLog.info("Step 13: Verify quantity 3 and the product subtotal");
            Product product = selectedProduct.get();
            BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(3));
            BigDecimal actualSubtotal = cartPage.waitForSubtotal(1, expectedSubtotal);
            assertQuantityAndSubtotal(cartPage.getProducts(), product, 3, actualSubtotal, expectedSubtotal);
        });

        ReportLog.assertAll();
    }
}
