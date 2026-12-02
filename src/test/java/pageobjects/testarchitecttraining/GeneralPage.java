package testarchitecttraining;

import constant.Constant;
import constant.MainMenu;
import core.driver.Browser;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import models.Product;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Slf4j
public class GeneralPage {

    // ---- Locator building blocks ----
    private static final String HEADER = "//div[@class='header-wrapper']";
    private static final String MINI_CART = HEADER + "//div[contains(@class,'et_b_header-cart')]//div[contains(@class,'et-mini-content')]";

    // ---- Dynamic locators (the %s is filled when we use them) ----
    private static final String MAIN_MENU_LINK = HEADER + "//div[contains(@class,'header-main-menu')]//a[normalize-space()='%s']";
    private static final String DEPARTMENT_LINK = HEADER + "//a[normalize-space()='%s']";
    private static final String MINI_CART_ITEMS = MINI_CART + "//li[contains(@class,'woocommerce-mini-cart-item')]";
    private static final String MINI_CART_ITEM = "(" + MINI_CART_ITEMS + ")[%s]";
    private static final String MINI_CART_ITEM_NAME = MINI_CART_ITEM + "//*[contains(@class,'product-title')]//a";
    private static final String MINI_CART_ITEM_QUANTITY_AND_PRICE = MINI_CART_ITEM + "//span[@class='quantity']";

    // ---- Notice Elements----
    private final Element storeNoticeDismissLink = new Element(Locator.css("a.woocommerce-store-notice__dismiss-link"), "Store notice - Dismiss Link");
    private final Element cookieOKBtn = new Element(Locator.id("cn-accept-cookie"), "Cookie notice - Ok Button");
    private final Element saleBoosterCloseBtn = new Element(Locator.xpath("//div[@id='sales-booster-popup' and contains(@class,'loaded')]" + "//span[contains(@class,'close')]"), "Sales popup - X button");

    // ---- Header Elements ----
    private final Element headerAccountLink = new Element(Locator.xpath(HEADER + "//div[contains(@class,'et_b_header-account')]/a"), "Header - My Account link");
    private final Element headerCartLink = new Element(Locator.xpath(HEADER + "//div[contains(@class,'et_b_header-cart')]/a"), "Header - Cart link");
    private final Element allDepartmentsTitle = new Element(Locator.xpath(HEADER + "//div[@class='secondary-title']"), "Header - All departments");
    private final Element miniCart = new Element(Locator.xpath(MINI_CART), "Mini cart");
    private final Element miniCartCheckoutBtn = new Element(Locator.xpath(MINI_CART + "//a[contains(@class,'btn-checkout')]"), "Mini cart - Checkout button");
    private final Element miniCartItems = new Element(Locator.xpath(MINI_CART_ITEMS), "Mini cart items");

    // ---- Claude-AI: Final exam mock (TC12, TC14) ----
    private final Element headerSearchTxt = new Element(Locator.xpath(HEADER + "//form[@role='search']//input[@name='s']"), "Header - Search box");
    private final Element headerSearchBtn = new Element(Locator.xpath(HEADER + "//form[@role='search']//button[@type='submit']"), "Header - Search button");
    private final Element miniCartSubtotal = new Element(Locator.xpath(MINI_CART + "//div[contains(@class,'woocommerce-mini-cart__total')]"
            + "//span[contains(@class,'woocommerce-Price-amount')]"), "Mini cart - Subtotal");


    // ---- Methods: Notices handle ----

    /**
     * Closes the store notice, the cookie notice and the sale booster popup when they are shown.
     */

    public void dismissNotices() {
        if (storeNoticeDismissLink.isDisplayed(Constant.QUICK_CHECK_TIMEOUT)) {
            storeNoticeDismissLink.click();
        }

        // The cookie notice fades in a few seconds after the page loads, so give it more time.
        if (cookieOKBtn.isDisplayed(Constant.COOKIE_NOTICE_TIMEOUT)) {
            cookieOKBtn.click();
        }

        // The Sales Booster Popup is added into the page after the page loads, shows up and disappear after a few seconds.
        // Clicking x to close it but when reload/navigate to other pages, it shows up again.
        if (saleBoosterCloseBtn.isDisplayed()) {
            saleBoosterCloseBtn.click();
        }
    }

    // ---- Methods: Navigation ----
    protected void scrollToTop() {
        Browser.executeScript("window.scrollTo(0, 0);");
    }

    public MyAccountPage gotoMyAccount() {
        scrollToTop();
        headerAccountLink.click();
        return new MyAccountPage();
    }

    public ProductListPage gotoDepartment(String departmentName) {
        Element departmentLink = Element.dynamic(DEPARTMENT_LINK, "Department [%s]", departmentName);
        scrollToTop();
        // On the Home Page, the list is already open. On other pages, it opens on mouse over.
        allDepartmentsTitle.hover();
        if (!departmentLink.isDisplayed(Constant.QUICK_CHECK_TIMEOUT)) {
            allDepartmentsTitle.click();
        }
        departmentLink.click();
        return new ProductListPage();
    }

    public void gotoMenu(MainMenu menu) {
        log.info("Go to Menu [{}]", menu.getMenu());
        scrollToTop();
        Element.dynamic(MAIN_MENU_LINK, "Main menu [%s]", menu.getMenu()).click();
    }

    public <T extends GeneralPage> T gotoMenu(MainMenu menu, Supplier<T> page) {
        gotoMenu(menu);
        return page.get();  //NOW create the page object
    }

    public CartPage gotoCart() {
        scrollToTop();
        headerCartLink.click();
        return new CartPage();
    }

    // ---- Mini Cart ----
    public void openMiniCart() {
        log.info("Open Mini Cart");
        scrollToTop();
        headerCartLink.hover();
        miniCart.waitUntilVisible();
    }

    /**
     * Reads every line within the mini cart. Each line looks like: "Product name" + "1 x $290.00".
     */
    public List<Product> getMiniCartProducts() {
        openMiniCart();
        List<Product> products = new ArrayList<>();
        for (int row = 1; row <= miniCartItems.count(); row++) {
            String name = Element.dynamic(MINI_CART_ITEM_NAME, "Mini cart name of row %s", row).getText();
            String quantityAndPrice = Element.dynamic(MINI_CART_ITEM_QUANTITY_AND_PRICE, "Mini cart quantity and price of row %s", row).getText();
            products.add(new Product(name, PriceUtils.parse(quantityAndPrice),
                    PriceUtils.parseQuantity(quantityAndPrice)));
        }
        return products;
    }

    public CheckoutPage clickMiniCartCheckout() {
        log.info("Click Checkout from Mini Cart");
        openMiniCart();
        miniCartCheckoutBtn.click();
        return new CheckoutPage();
    }

    public ProductListPage gotoShop() {
        scrollToTop();
        Element shopLink = Element.dynamic(MAIN_MENU_LINK, "Header - Shop link", "Shop");
        shopLink.click();
        return new ProductListPage();
    }

    // ---- Claude-AI: Final exam mock (TC12, TC14) ----

    /**
     * Claude-AI: Types a keyword into the Search box on the header and clicks the Search button.
     * Then waits until the Search Results page for that keyword is shown.
     */
    public SearchResultPage searchProduct(String keyword) {
        log.info("Search product with keyword [{}]", keyword);
        scrollToTop();
        headerSearchTxt.type(keyword);
        headerSearchBtn.click();
        return new SearchResultPage().waitUntilLoaded(keyword);
    }

    /**
     * Claude-AI: Reads the Subtotal at the bottom of the mini cart, e.g. "$580.00" -> 580.00
     */
    public BigDecimal getMiniCartSubtotal() {
        log.info("Get Mini Cart subtotal");
        openMiniCart();
        return PriceUtils.parse(miniCartSubtotal.getText());
    }
}
