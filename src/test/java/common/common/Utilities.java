package common.common;

import common.constant.Constant;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import core.driver.Browser;
import core.driver.DriverManager;

import java.time.Duration;
import java.util.*;

public class Utilities {

    /* Actions */
    public static WebElement findElement(By locator) {
        return DriverManager.getDriver().findElement(locator);
    }

    public static List<WebElement> findElements(By locator) {
        return DriverManager.getDriver().findElements(locator);
    }

    public static WebElement findElement(String locator, Object... args) {
        return findElement(By.xpath(String.format(locator, args)));
    }

    public static By getLocatorElement(String locator, Object... args) {
        return By.xpath(String.format(locator, args));
    }

    public static void open(String url) {
        Browser.navigateTo(url);
    }

    public static void reload() {
        DriverManager.getDriver().navigate().refresh();
    }

    public static void clear(By locator) {
        waitForVisible(locator);
        findElement(locator).clear();
    }

    public static void enter(By locator, String string) {
        waitForVisible(locator);
        scrollToElement(locator);
        clear(locator);
        findElement(locator).sendKeys(string);
    }

    public static String getText(By locator) {
        waitForVisible(locator);
        return findElement(locator).getText();
    }

    public static String getText(String locator, Object... args) {
        By locatorElement = getLocatorElement(locator, args);
        waitForVisible(locatorElement);
        return findElement(locatorElement).getText();
    }

    public static void click(By locator) {
        waitForVisible(locator);
        scrollToElement(locator);
        waitForClickable(locator);
        findElement(locator).click();
    }

    public static void click(WebElement element) {
        scrollToElement(element);
        element.click();
    }

    /* Hover */
    public static void hover(By locator) {
        Actions actions = new Actions(DriverManager.getDriver());
        actions.moveToElement(findElement(locator)).perform();
    }

    /* Select */
    public static void selectByVisibleText(WebElement element, String text) {
        scrollToElement(element);
        Select select = new Select(element);
        select.selectByVisibleText(text);
    }

    public static String getFirstSelectedText(WebElement element) {
        Select select = new Select(element);
        return select.getFirstSelectedOption().getText().trim();
    }

    /* Scroll */
    public static void scrollToElement(By locator) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", findElement(locator));
    }

    public static void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    /* Wait */
    public static void waitForClickable(By locator) {
        waitForClickable(locator, Constant.TIMEOUT);
    }

    public static void waitForClickable(By locator, int timeout) {
        Browser.suppressAds();
        WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void waitForVisible(By locator) {
        waitForVisible(locator, Constant.TIMEOUT);
    }

    public static void waitForVisible(By locator, int timeout) {
        Browser.suppressAds();
        WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeout));
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /* Wait Alert */
    public static Alert waitForAlertVisible() {
        return waitForAlertVisible(Constant.TIMEOUT);
    }

    public static Alert waitForAlertVisible(int timeout) {
        WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeout));
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    /* Switch To */
    public static void switchToFirstTab() {
        List<String> tabs = new ArrayList<>(DriverManager.getDriver().getWindowHandles());
        DriverManager.getDriver().switchTo().window(tabs.getFirst());
    }

    public static void switchToAndOpened(String url) {
        DriverManager.getDriver().switchTo().newWindow(WindowType.TAB);
        DriverManager.getDriver().get(url);
    }

    public static void switchToLastTab() {
        Set<String> windows = DriverManager.getDriver().getWindowHandles();
        String lastWindow = windows.toArray(new String[0])[windows.size() - 1];
        DriverManager.getDriver().switchTo().window(lastWindow);
    }

    // Alert

    public static void acceptAlertConfirmation() {
        waitForAlertVisible().accept();
    }

    /* Handle Table */
    public static Map<String, Integer> getHeaderIndexMap(WebElement table) {

        List<WebElement> headers = table.findElements(By.tagName("th"));

        Map<String, Integer> headerIndexMap = new HashMap<>();

        for (int i = 0; i < headers.size(); i++) {
            headerIndexMap.put(headers.get(i).getText().trim(), i + 1);
        }

        return headerIndexMap;
    }

    public static String getCellText(WebElement row, Map<String, Integer> headerMap, String headerName) {

        Integer index = headerMap.get(headerName);
        if (index == null) {
            throw new RuntimeException("Header not found: " + headerName);
        }

        List<WebElement> cells = row.findElements(By.tagName("td"));

        return cells.get(index - 1).getText().trim();
    }

}
