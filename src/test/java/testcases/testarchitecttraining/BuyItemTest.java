package testarchitecttraining;

import constant.Constant;
import constant.ViewMode;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.Product;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;

import java.util.List;

import static assertions.ProductAssert.assertSameProducts;

/**
 * Test case list: TC_01, TC_02, TC_03.
 */

public class BuyItemTest extends TestBase {
    @Test(description = "TC_01 - Verify users can buy an item successfully")
    public void TC01() {
        SoftAssert softAssert = new SoftAssert();
        // Precondition: Register a valid account
        // 1. Open browser and go to https://demo.testarchitect.com/
        // 2. Login with valid credentials
        Account account = AccountFlow.registerNewAccount();
        BillingInfo billing = DataFactory.randomBillingInfo(account.getEmail());

        // 3. Navigate to All departments section
        // 4. Select Electronic Components & Supplies
        ProductListPage productListPage = new HomePage().gotoDepartment(Constant.DEPARTMENT_ELECTRONIC);

        // 5. Verify the items should be displayed as a grid
        softAssert.assertEquals(productListPage.getViewMode(), ViewMode.GRID, "Products are not displayed as a " + ViewMode.GRID);

        // 6. Switch view to list
        // 7. Verify the items should be displayed as a list
        productListPage.switchView(ViewMode.LIST);
        softAssert.assertEquals(productListPage.getViewMode(), ViewMode.LIST, "Products are not displayed as a " + ViewMode.LIST);

        // 8. Select any item randomly to purchase
        // 9. Click 'Add to Cart'
        Product product = productListPage.addRandomProductToCart();
        List<Product> expectedProducts = List.of(product);

        // 10. Go to the cart
        // 11. Verify item details in mini content
        assertSameProducts(softAssert, productListPage.getMiniCartProducts(), expectedProducts, "Product is not displayed in Mini Cart");

        // 12. Click on Checkout
        // 13. Verify Checkout page displays
        // 14. Verify item details in order
        CheckoutPage checkoutPage = productListPage.clickMiniCartCheckout();
        assertSameProducts(softAssert, checkoutPage.getProducts(), expectedProducts, "Product is not displayed in Your Order Summary");

        // 15. Fill the billing details with default payment method
        checkoutPage.fillBillingDetails(billing);

        // 16. Click on PLACE ORDER, Verify Order status page displays
        OrderReceivedPage orderReceivedPage = checkoutPage.placeOrder();
        softAssert.assertEquals(orderReceivedPage.getMessage(), Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message is not displayed correctly");

        // 17. Verify the Order details with billing and item information\
        assertSameProducts(softAssert, orderReceivedPage.getProducts(), expectedProducts, "Order details are not correct");

        softAssert.assertAll();
    }
}
