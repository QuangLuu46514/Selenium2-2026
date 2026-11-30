package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Product;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static assertions.ProductAssert.assertSameProducts;
import static org.testng.Assert.assertEquals;

public class ClearCartTest extends TestBase {
    @Test(description = "TC_08 - Verify users can clear the cart")
    public void TC08() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        CartPage cartPage = new CartPage();
        List<Product> expectedProducts = new ArrayList<>();

        ReportLog.step("Step 1-2: Prepare a logged-in account", () -> {
            ReportLog.info("Step 1: Open the TestArchitect demo site");
            ReportLog.info("Step 2: Register a test account and log in");
            AccountFlow.registerAndAutoLogin();
        });

        ReportLog.step("Step 3-4: Add products and open the cart", () -> {
            ReportLog.info("Step 3: Open the Shop and add two products");
            myAccountPage.gotoShop();
            expectedProducts.addAll(shopPage.addDistinctProductsToCart(2));

            ReportLog.info("Step 4: Open the shopping cart");
            shopPage.gotoCart();
        });

        ReportLog.verify("Step 5: Verify the products in the cart", () -> {
            ReportLog.info("Step 5: Compare the cart rows with the two added products");
            assertSameProducts(cartPage.getProducts(), expectedProducts, "Cart");
        });

        ReportLog.step("Step 6: Clear the shopping cart", () -> {
            ReportLog.info("Step 6: Click Clear shopping cart and accept the confirmation");
            cartPage.clearCart();
        });

        ReportLog.verify("Step 7: Verify the empty cart page", () -> {
            ReportLog.info("Step 7: Check the empty cart heading");
            assertEquals(cartPage.getEmptyCartMessage(), "YOUR SHOPPING CART IS EMPTY", "Empty cart heading");
        });

        ReportLog.assertAll();
    }
}
