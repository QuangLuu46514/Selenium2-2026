package core.element;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import core.common.constant.TimeoutConstants;
import core.driver.DriverManager;
import core.driver.Browser;
import core.report.ReportLog;
import core.enums.LocatorType;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.interactions.Actions;

@Getter
@Slf4j
public class Element {

    private final Locator locator;
    private final String name;

    public Element(Locator locator, String name) {
        this.locator = locator;
        this.name = name;
    }

    public Element(Locator locator) {
        this(locator, locator.toString());
    }

    public Element(LocatorType type, String value) {
        this(new Locator(type, value));
    }

    public Element(String xpath) {
        this(Locator.xpath(xpath));
    }

    public static Element dynamic(String xpathTemplate, String nameTemplate, Object... args) {
        return new Element(Locator.dynamicXpath(xpathTemplate, args), String.format(nameTemplate, args));
    }

    public By getBy() {
        return locator.getBy();
    }

    private WebDriver driver() {
        return DriverManager.getDriver();
    }

    private <T> T waitFor(Function<WebDriver, T> condition, Duration timeout, String state) {
        try {
            Browser.suppressAds();
            return new WebDriverWait(driver(), timeout, TimeoutConstants.POLLING_INTERVAL).until(condition);
        } catch (TimeoutException e) {
            throw new TimeoutException(String.format("[%s] was not %s after %ds. Locator: %s",
                    name, state, timeout.toSeconds(), locator), e);
        }
    }

    private WebElement findVisibleElement() {
        return waitFor(ExpectedConditions.visibilityOfElementLocated(getBy()), TimeoutConstants.WAIT_TIMEOUT, "visible");
    }

    private WebElement findClickableElement() {
        return waitFor(ExpectedConditions.elementToBeClickable(getBy()), TimeoutConstants.WAIT_TIMEOUT, "clickable");
    }

    public Element click() {
        log.info("Click [{}]", name);
        ReportLog.info("Click [" + name + "]");
        scrollTo();
        findClickableElement().click();
        return this;
    }

    public Element type(String text) {
        log.info("Type into [{}]", name);
        ReportLog.info("Type into [" + name + "]");
        scrollTo();
        WebElement element = findVisibleElement();
        element.clear();
        element.sendKeys(text);
        return this;
    }

    public Element waitUntilVisible() {
        findVisibleElement();
        return this;
    }

    public Element waitUntilVisible(Duration timeout) {
        waitFor(ExpectedConditions.visibilityOfElementLocated(getBy()), timeout, "visible");
        return this;
    }

    public Element scrollTo() {
        Browser.executeScript("arguments[0].scrollIntoView({block:'center'});", findVisibleElement());
        return this;
    }

    public Element hover() {
        scrollTo();
        new Actions(driver()).moveToElement(findVisibleElement()).perform();
        return this;
    }

    public String getText() {
        return findVisibleElement().getText();
    }

    public String getAttribute(String attribute) {
        return findVisibleElement().getAttribute(attribute);
    }

    public Element selectByVisibleText(String text) {
        ReportLog.info("Select option in [" + name + "]");
        scrollTo();
        new Select(findVisibleElement()).selectByVisibleText(text);
        return this;
    }

    public String getFirstSelectedText() {
        return new Select(findVisibleElement()).getFirstSelectedOption().getText().trim();
    }

    public List<Element> findAll() {
        return IntStream.rangeClosed(1, driver().findElements(getBy()).size())
                .mapToObj(index -> {
                    if (locator.getType() == LocatorType.XPATH) {
                        return new Element(Locator.xpath("(" + locator.getValue() + ")[" + index + "]"),
                                name + " [" + index + "]");
                    }
                    throw new IllegalStateException("findAll requires an XPath locator: " + locator);
                }).toList();
    }

    public boolean exists() {
        return !driver().findElements(getBy()).isEmpty();
    }

    public boolean isDisplayed() {
        try {
            List<WebElement> found = driver().findElements(getBy());
            return !found.isEmpty() && found.getFirst().isDisplayed();
        } catch (WebDriverException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return name + " (" + locator + ")";
    }

}
