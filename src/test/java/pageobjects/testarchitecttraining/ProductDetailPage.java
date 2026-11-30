package testarchitecttraining;

import core.element.Element;
import core.element.Locator;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProductDetailPage extends GeneralPage {
    private static final String REVIEW_STAR_LINK = "#commentform .stars a.star-%d";
    private static final String REVIEW_RATING_BY_COMMENT = "//div[@id='comments']//li[.//div[contains(@class,'description')]"
            + "//p[normalize-space()='%s']]//*[contains(@class,'star-rating')]";
    private static final Pattern REVIEW_COUNT = Pattern.compile("\\((\\d+)\\)");

    private final Element reviewsTab = new Element(Locator.id("tab_reviews"), "Reviews tab");
    private final Element reviewsPanel = new Element(Locator.id("reviews"), "Reviews panel");
    private final Element reviewText = new Element(Locator.id("comment"), "Review text");
    private final Element submitReviewButton = new Element(Locator.css("#commentform #submit"), "Submit review");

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
}
