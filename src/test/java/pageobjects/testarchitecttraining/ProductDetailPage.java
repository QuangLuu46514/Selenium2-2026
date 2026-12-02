package testarchitecttraining;

import core.common.constant.TimeoutConstants;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ProductDetailPage extends GeneralPage {
    private static final String REVIEW_STAR_LINK = "#commentform .stars a.star-%d";
    private static final String REVIEW_RATING_BY_COMMENT = "//div[@id='comments']//li[.//div[contains(@class,'description')]"
            + "//p[normalize-space()='%s']]//*[contains(@class,'star-rating')]";
    private static final Pattern REVIEW_COUNT = Pattern.compile("\\((\\d+)\\)");

    private final Element reviewsTab = new Element(Locator.id("tab_reviews"), "Reviews tab");
    private final Element reviewsPanel = new Element(Locator.id("reviews"), "Reviews panel");
    private final Element reviewText = new Element(Locator.id("comment"), "Review text");
    private final Element submitReviewButton = new Element(Locator.css("#commentform #submit"), "Submit review");

    // ---- Claude-AI: Final exam mock (TC14) ----
    private static final String ADD_TO_CART_FORM = "//form[contains(@class,'cart')]";
    private final Element productNameLbl = new Element(Locator.xpath("//h1[contains(@class,'product_title')]"), "Product detail - Name");
    // The page has more prices (related products), so look only inside the main product information block.
    private final Element productPriceLbl = new Element(Locator.xpath("//div[contains(@class,'product-information-inner')]//p[@class='price']"), "Product detail - Price");
    private final Element quantityTxt = new Element(Locator.xpath(ADD_TO_CART_FORM + "//input[contains(@class,'qty')]"), "Product detail - Quantity");
    private final Element addToCartBtn = new Element(Locator.xpath(ADD_TO_CART_FORM + "//button[contains(@class,'single_add_to_cart_button')]"), "Product detail - Add to cart button");
    // After the product is added, the site adds the class "added" to the button.
    private final Element addedToCartBtn = new Element(Locator.xpath(ADD_TO_CART_FORM + "//button[contains(@class,'single_add_to_cart_button') and contains(@class,'added')]"),
            "Product detail - Add to cart button (added state)");

    public void openReviews() {
        if (!reviewsPanel.isDisplayed()) {
            reviewsTab.click();
        }
        reviewsPanel.waitUntilVisible();
    }

    public void submitReview(int stars, String comment) {
        new Element(Locator.css(REVIEW_STAR_LINK.formatted(stars)), "Review rating").scrollIntoView().click();
        reviewText.type(comment);
        submitReviewButton.click();
    }

    public int getReviewCount() {
        Matcher count = REVIEW_COUNT.matcher(reviewsTab.getText());
        return count.find() ? Integer.parseInt(count.group(1)) : 0;
    }

    public List<String> getReviewRatings(String comment) {
        return Element.dynamic(REVIEW_RATING_BY_COMMENT, "Rating for review %s", comment).findAll().stream()
                .map(rating -> rating.getAttribute("aria-label"))
                .toList();
    }

    // ---- Claude-AI: Final exam mock (TC14) ----

    public String getProductName() {
        log.info("Get product name on detail page");
        return productNameLbl.getText();
    }

    /**
     * Claude-AI: A sale product shows "$1,999.00 $1,000.00". PriceUtils.parse() takes the LAST amount (the sale price).
     */
    public BigDecimal getProductPrice() {
        log.info("Get product price on detail page");
        return PriceUtils.parse(productPriceLbl.getText());
    }

    /**
     * Claude-AI: type() clears the box first, then types the new number.
     */
    public ProductDetailPage enterQuantity(int quantity) {
        log.info("Enter quantity [{}]", quantity);
        quantityTxt.type(String.valueOf(quantity));
        return this;
    }

    /**
     * Claude-AI: Clicks Add to cart and waits until the button shows the "added" state.
     */
    public ProductDetailPage addToCart() {
        log.info("Click Add to cart on detail page");
        addToCartBtn.click();
        addedToCartBtn.waitUntilPresent(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return this;
    }
}
