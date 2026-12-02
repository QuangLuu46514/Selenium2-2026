package testarchitecttraining;

import core.common.constant.TimeoutConstants;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;

/**
 * Claude-AI: The page shown after searching from the header, e.g. "Search Results for “Beats”".
 * It extends ProductListPage because the results use the same product list
 * (so getProductNames(), getProductCount()... can be used here too).
 */
@Slf4j
public class SearchResultPage extends ProductListPage {
    // The page title has the keyword inside, e.g. Search results for “Beats”
    // (the site shows it in UPPER CASE with CSS, but XPath reads the real text in the HTML).
    private static final String SEARCH_TITLE = "//h1[contains(normalize-space(),'Search results for') and contains(normalize-space(),'%s')]";

    private final Element noProductsFoundTitle = new Element(Locator.xpath("//div[contains(@class,'empty-category-block')]/h2"),
            "Search - No products found title");

    /**
     * Waits until the title of the result page has the keyword.
     * Important: the Home page also has a product list, so without this wait
     * we could read the products of the OLD page.
     */
    public SearchResultPage waitUntilLoaded(String keyword) {
        log.info("Wait for the Search Results page of [{}]", keyword);
        Element.dynamic(SEARCH_TITLE, "Search results title for [%s]", keyword).waitUntilVisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return this;
    }

    /**
     * The title shown when nothing matches the keyword.
     * The site shows it in UPPER CASE with CSS, so compare it ignoring case.
     */
    public String getNoProductsFoundTitle() {
        return noProductsFoundTitle.waitUntilVisible().getText();
    }
}
