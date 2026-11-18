package testarchitecttraining;

import constant.Constant;
import constant.ViewMode;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.Product;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;
import core.report.ReportLog;

import static utils.TextUtils.normalizeText;

import java.util.List;

import static assertions.ProductAssert.assertSameProducts;

/**
 * Test case list: TC_01, TC_02, TC_03.
 */

public class BuyItemTest extends TestBase {
    @Test(description = "TC_01 - Verify users can buy an item successfully")
    public void TC01() {

        ReportLog.info("Precondition: Register a valid account");
        Account account = AccountFlow.registerNewAccount();
        BillingInfo billing = DataFactory.randomBillingInfo(account.getEmail());

        ReportLog.info("Open Electronic Components & Supplies");
        ProductListPage productListPage = new HomePage().gotoDepartment(Constant.DEPARTMENT_ELECTRONIC);

        // 1. Open browser and go to https://demo.testarchitect.com/
        // 2. Login with valid credentials
        // 3. Navigate to All departments section
        // 4. Select Electronic Components & Supplies
        // 5. Verify the items should be displayed as a grid

        ReportLog.step("Verify products are displayed as GRID", () -> {
            Assert.assertEquals(productListPage.getViewMode(), ViewMode.GRID, "Product are not displayed as grid");
        });

        // 6. Switch view to list
        // 7. Verify the items should be displayed as a list

        ReportLog.step("Switch to LIST and verify the view", () -> {
            productListPage.switchView(ViewMode.LIST);

            Assert.assertEquals(productListPage.getViewMode(), ViewMode.LIST, "Products are not displayed as LIST");

        });

        // 8. Select any item randomly to purchase
        // 9. Click 'Add to Cart'
        // 10. Go to the cart
        // 11. Verify item details in mini content

        ReportLog.info("Select a random product and add it to cart");

        Product product = productListPage.addRandomProductToCart();
        List<Product> expectedProducts = List.of(product);

        ReportLog.step("Verify product details in mini cart", () -> {
            SoftAssert assertions = new SoftAssert();
            assertSameProducts(assertions, productListPage.getMiniCartProducts(), expectedProducts, "Product is not displayed in Mini Cart");
            assertions.assertAll();
        });


        // 12. Click on Checkout
        // 13. Verify Checkout page displays
        // 14. Verify item details in order
        ReportLog.info("Proceed to checkout");
        CheckoutPage checkoutPage = productListPage.clickMiniCartCheckout();

        ReportLog.step("Verify product details in order summary", () -> {
            SoftAssert assertions = new SoftAssert();

            assertSameProducts(assertions, checkoutPage.getProducts(), expectedProducts, "Product is not displayed in Your Order Summary");
            assertions.assertAll();

        });

        // 15. Fill the billing details with default payment method

        ReportLog.step("Fill billing details", () -> {
            checkoutPage.fillBillingDetails(billing);
        });

        // 16. Click on PLACE ORDER, Verify Order status page displays

        ReportLog.info("Place order");
        OrderReceivedPage orderReceivedPage = checkoutPage.placeOrder();

        ReportLog.step("Verify order confirmation message", () -> {
            Assert.assertEquals(orderReceivedPage.getMessage(), Constant.ORDER_RECEIVED_MESSAGE, "Order confirmation message is not displayed correctly");
        });

        // 17. Verify the Order details with billing and item information

        ReportLog.step("Verify purchased products in order details", () -> {
            SoftAssert assertions = new SoftAssert();

            assertSameProducts(assertions, orderReceivedPage.getProducts(), expectedProducts, "Order details are not correct");

            assertions.assertAll();
        });
        ReportLog.step("Verify billing details in order", () -> {
            SoftAssert assertions = new SoftAssert();

            String actualBilling = normalizeText(orderReceivedPage.getBillingAddressText());

            String fullName = billing.getFirstName() + " " + billing.getLastName();

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(fullName)),
                    "Billing full name is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getStreetAddress())),
                    "Billing street address is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getCity())),
                    "Billing city is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getCountry())),
                    "Billing country is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getPhoneNumber())),
                    "Billing phone number is incorrect"
            );

            assertions.assertTrue(
                    actualBilling.contains(normalizeText(billing.getEmail())),
                    "Billing email is incorrect"
            );

            assertions.assertAll();
        });
    }

    @Test(description = "TC_06 - Verify a guest can place an order")
    public void TC06() {
        ReportLog.info("Open the home page as a guest");
        HomePage homePage = new HomePage().open();

        ReportLog.info("Navigate to the Shop page");
        ProductListPage productListPage = homePage.gotoShop();

        ReportLog.step("Add the first product to the cart", () -> {
            productListPage.addProductToCart(1);
        });

        ReportLog.info("Open the Cart page");
        CartPage cartPage = productListPage.gotoCart();

        ReportLog.info("Proceed from Cart to Checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        BillingInfo billing = DataFactory.randomBillingInfo("guest@example.com");
        ReportLog.step("Fill in guest billing details", () -> {
            checkoutPage.fillBillingDetails(billing);
        });

        ReportLog.info("Place the order as a guest");
        OrderReceivedPage orderReceivedPage = checkoutPage.placeOrder();

        ReportLog.step("Verify the order confirmation message", () -> {
            Assert.assertEquals(
                    orderReceivedPage.getMessage(),
                    Constant.ORDER_RECEIVED_MESSAGE,
                    "Guest order confirmation message is incorrect"
            );
        });
    }
}
