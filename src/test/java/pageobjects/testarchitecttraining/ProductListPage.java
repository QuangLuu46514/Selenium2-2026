package testarchitecttraining;

import common.Random;
import constant.Constant;
import constant.ViewMode;
import core.common.constant.TimeoutConstants;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import models.Product;
import models.SaleProduct;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;


/**
 * A page that lists products - category page.
 */
@Slf4j
public class ProductListPage extends GeneralPage {
    // ---- Locators ----
    private static final String PRODUCTS_CONTAINER = "//div[contains(concat(' ', @class, ' '), ' products-loop ')]";
    private static final String PRODUCTS_CONTAINER_IN_VIEW = PRODUCTS_CONTAINER + "[contains(@class,'products-%s')]";
    private static final String VIEW_SWITCH_BTN = "//div[@class='view-switcher']//div[contains(@class,'switch-%s')]";
    private static final String PRODUCT = "(" + PRODUCTS_CONTAINER + "//div[contains(@class,'type-product')])[%s]";
    private static final String PRODUCT_DETAILS = PRODUCT + "//div[contains(@class,'product-details')]";
    private static final String PRODUCT_TITLE_LINK = PRODUCT_DETAILS + "//h2[contains(@class,'product-title')]/a";
    private static final String PRODUCT_PRICE = PRODUCT_DETAILS + "//span[@class='price']";
    private static final String ADD_TO_CART_BTN = PRODUCT_DETAILS + "//a[contains(@class,'add_to_cart_button')]";
    private static final String ADDED_TO_CART_BUTTON = PRODUCT_DETAILS + "//a[contains(@class,'add_to_cart_button') and contains(@class,'added')]";

    // ---- Elements ----
    private final Element productsLoader = new Element(Locator.xpath("//div[contains(@class,'et-loader') and contains(@class,'product-ajax')"
            + " and contains(@class,'loading')]"), "Products loader");
    private final Element productContainer = new Element(Locator.xpath(PRODUCTS_CONTAINER), "Product container");
    private final Element products = new Element(Locator.xpath(PRODUCTS_CONTAINER + "//div[contains(@class, 'type-product')]"), "Products");
    private final Element sortOrder = new Element(Locator.css("select.orderby"), "Product sort order");

    // ---- Claude-AI: Final exam mock (TC15) ----
    // A product card on sale has the badge <span class="onsale">Sale</span>.
    // [.//span[...]] means: keep only the cards that HAVE this badge inside.
    private static final String SALE_PRODUCTS = PRODUCTS_CONTAINER + "//div[contains(@class,'type-product')][.//span[contains(@class,'onsale')]]";
    private static final String SALE_PRODUCT = "(" + SALE_PRODUCTS + ")[%s]";
    private static final String SALE_PRODUCT_NAME = SALE_PRODUCT + "//h2[contains(@class,'product-title')]/a";
    // The old price is inside <del> (crossed out), the sale price is inside <ins>.
    private static final String SALE_PRODUCT_OLD_PRICE = SALE_PRODUCT + "//span[@class='price']/del";
    private static final String SALE_PRODUCT_NEW_PRICE = SALE_PRODUCT + "//span[@class='price']/ins";
    private final Element saleProducts = new Element(Locator.xpath(SALE_PRODUCTS), "Sale products");

    // ---- Methods ----
    public ViewMode getViewMode() {
        log.info("Get current Product view mode");
        String cssClass = productContainer.getAttribute("class");
        return cssClass.contains(" products-" + ViewMode.GRID.getValue()) ? ViewMode.GRID : ViewMode.LIST;
    }

    public ProductListPage switchView(ViewMode viewMode) {
        log.info("Switch to view [{}]", viewMode.getValue());
        Element.dynamic(VIEW_SWITCH_BTN, "View switcher [%s]", viewMode.getValue()).click();
        // Wait until the product container really shows the new view, then wait for the reload to finish.
        Element.dynamic(PRODUCTS_CONTAINER_IN_VIEW, "Product container in [%s] view", viewMode.getValue())
                .waitUntilPresent(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        waitForProductsLoaded();
        return this;
    }

    public void waitForProductsLoaded() {
        // The loader can show up late, so give it up to 3 seconds to appear before waiting for it to go away.
        productsLoader.isDisplayed(Constant.LOADER_APPEAR_TIMEOUT);
        productsLoader.waitUntilInvisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
    }

    public int getProductCount() {
        log.info("Get total products on page");
        products.waitUntilPresent();
        return products.count();
    }

    public String getProductName(int position) {
        log.info("Get product name at position [{}]", position);
        return Element.dynamic(ADD_TO_CART_BTN, "Add to cart button of product #%s", position).getAttribute("data-product_name");
    }

    public BigDecimal getProductPrice(int position) {
        log.info("Get product price at position [{}]", position);
        return PriceUtils.parse(Element.dynamic(PRODUCT_PRICE, "Price of product #%s", position).getText());
    }

    public void sortByPriceAscending() {
        sortOrder.selectByVisibleText("Sort by price: low to high");
        waitForProductsLoaded();
    }

    public void sortByPriceDescending() {
        sortOrder.selectByVisibleText("Sort by price: high to low");
        waitForProductsLoaded();
    }

    public List<BigDecimal> getDisplayedPrices() {
        int productCount = getProductCount();
        List<BigDecimal> prices = new ArrayList<>(productCount);
        for (int position = 1; position <= productCount; position++) {
            prices.add(getProductPrice(position));
        }
        return prices;
    }

    public Product addProductToCart(int position) {
        log.info("Add product to cart at position [{}] ", position);
        Product product = new Product(getProductName(position), getProductPrice(position), 1);
        Element.dynamic(ADD_TO_CART_BTN, "Add to cart button of product #%s", position).scrollIntoView().jsClick();
        Element.dynamic(ADDED_TO_CART_BUTTON, "Added state of product #%s", position).waitUntilPresent(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return product;
    }

    public ProductDetailPage openProductDetails(int position) {
        Element.dynamic(PRODUCT_TITLE_LINK, "Product title link #%s", position).click();
        return new ProductDetailPage();
    }

    public Product addRandomProductToCart() {
        int position = Random.randomNumber(1, getProductCount());
        log.info("Add random product to cart at position [{}]", position);
        return addProductToCart(position);
    }

    /**
     * Adds the first "count" products of the page (position 1,2,3...) and returns them.
     * Not random on purpose.
     */
    public List<Product> addDistinctProductsToCart(int count) {
        List<Product> added = new ArrayList<>();
        for (int position = 1; position <= count; position++) {
            added.add(addProductToCart(position));
        }
        return added;
    }

    // ---- Claude-AI: Final exam mock (TC12, TC15) ----

    /**
     * Claude-AI: Names of all products shown on the page, read from the product titles.
     */
    public List<String> getProductNames() {
        int productCount = getProductCount();
        log.info("Get names of [{}] products", productCount);
        List<String> names = new ArrayList<>();
        for (int position = 1; position <= productCount; position++) {
            names.add(Element.dynamic(PRODUCT_TITLE_LINK, "Product title link #%s", position).getText());
        }
        return names;
    }

    /**
     * Claude-AI: Reads every product that has the "Sale" badge: name, old price and sale price.
     */
    public List<SaleProduct> getSaleProducts() {
        products.waitUntilPresent();
        int saleCount = saleProducts.count();
        log.info("Found [{}] sale products on the page", saleCount);
        List<SaleProduct> result = new ArrayList<>();
        for (int position = 1; position <= saleCount; position++) {
            String name = Element.dynamic(SALE_PRODUCT_NAME, "Name of sale product #%s", position).getText();
            String oldPriceText = Element.dynamic(SALE_PRODUCT_OLD_PRICE, "Old price of sale product #%s", position).getText();
            String salePriceText = Element.dynamic(SALE_PRODUCT_NEW_PRICE, "Sale price of sale product #%s", position).getText();
            result.add(new SaleProduct(name, PriceUtils.parse(oldPriceText), PriceUtils.parse(salePriceText)));
        }
        return result;
    }
}
