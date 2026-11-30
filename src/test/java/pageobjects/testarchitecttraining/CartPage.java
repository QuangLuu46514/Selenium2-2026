package testarchitecttraining;

import core.common.constant.TimeoutConstants;
import core.driver.Browser;
import core.driver.DriverManager;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import models.Product;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The Shopping cart page/
 */
@Slf4j
public class CartPage extends GeneralPage {

    // ---- Locators ----
    private static final String CART_ROWS = "//tr[contains(@class,'woocommerce-cart-form__cart-item')]";
    private static final String CART_ROW = "(" + CART_ROWS + ")[%s]";
    private static final String ROW_NAME = CART_ROW + "//a[contains(@class,'product-title')]";
    private static final String ROW_PRICE = CART_ROW + "//td[contains(@class,'product-price')]";
    private static final String ROW_QUANTITY = CART_ROW + "//input[contains(@class,'qty')]";

    // ---- Elements ----
    private final Element cartTable = new Element(Locator.xpath("//table[contains(@class,'woocommerce-cart-form__contents')]"), "Cart table");
    private final Element cartRows = new Element(Locator.xpath(CART_ROWS), "Cart rows");
    private final Element proceedToCheckoutBtn = new Element(
            Locator.xpath("//a[contains(@class,'checkout-button')]"), "Proceed to checkout button");
    private final Element clearCartButton = new Element(
            Locator.css(".woocommerce-cart-form .clear-cart"), "Clear shopping cart");
    private final Element emptyCartHeading = new Element(
            Locator.css(".cart-empty h1"), "Empty cart heading");
    private final Element updateCartButton = new Element(Locator.css("[name='update_cart']"), "Update Cart");
    private final Element updateOverlay = new Element(Locator.css(".woocommerce .blockUI.blockOverlay"), "Cart update overlay");


    // ---- Methods ----

    /**
     * Count the total product lines in cart page.
     */
    public int getProductCount() {
        cartTable.waitUntilVisible();
        return cartRows.count();
    }

    /**
     * Reads every product row of the cart (name, unit price, quantity).
     */
    public List<Product> getProducts() {
        List<Product> products = new ArrayList<>();
        for (int row = 1; row <= getProductCount(); row++) {
            String name = Element.dynamic(ROW_NAME, "Cart name of row %s", row).getText();
            BigDecimal price = PriceUtils.parse(Element.dynamic(ROW_PRICE, "Cart price of row %s", row).getText());
            String quantity = Element.dynamic(ROW_QUANTITY, "Cart quantity of row %s", row).getDomProperty("value");
            products.add(new Product(name, price, Integer.parseInt(quantity)));
        }
        return products;
    }

    /**
     * Click Proceed to checkout button
     */
    public CheckoutPage proceedToCheckout() {
        log.info("Click Proceed to checkout button");
        proceedToCheckoutBtn.scrollIntoView().click();
        return new CheckoutPage();
    }

    public void clearCart() {
        clearCartButton.click();
        Browser.acceptAlert();
    }

    public String getEmptyCartMessage() {
        return emptyCartHeading.waitUntilVisible().getText();
    }

    public void increaseQuantity(int row) {
        Element.dynamic(ROW_QUANTITY + "/../span[@class='plus']",
                "Increase quantity in row %s", row).click();
        waitForCartUpdate();
    }

    public void decreaseQuantity(int row) {
        Element.dynamic(ROW_QUANTITY + "/../span[@class='minus']",
                "Decrease quantity in row %s", row).click();
        waitForCartUpdate();
    }

    public void enterQuantity(int row, int quantity) {
        Element.dynamic(ROW_QUANTITY, "Cart quantity of row %s", row).type(String.valueOf(quantity));
    }

    public void updateCart() {
        updateCartButton.click();
        waitForCartUpdate();
    }

    public BigDecimal waitForSubtotal(int row, BigDecimal expectedSubtotal) {
        Element subtotal = Element.dynamic(CART_ROW + "//td[contains(@class,'product-subtotal')]",
                "Subtotal of cart row %s", row);
        return new WebDriverWait(DriverManager.getDriver(), TimeoutConstants.WAIT_TIMEOUT,
                TimeoutConstants.POLLING_INTERVAL)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Expected cart row " + row + " subtotal to update to " + expectedSubtotal)
                .until(driver -> {
                    String text = driver.findElement(subtotal.getBy()).getText();
                    if (text.isBlank()) {
                        return null;
                    }
                    BigDecimal actualSubtotal = PriceUtils.parse(text);
                    return actualSubtotal.compareTo(expectedSubtotal) == 0 ? actualSubtotal : null;
                });
    }

    private void waitForCartUpdate() {
        updateOverlay.isDisplayed(Duration.ofSeconds(2));
        updateOverlay.waitUntilInvisible();
    }
}
