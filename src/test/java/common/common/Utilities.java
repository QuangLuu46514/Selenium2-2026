package common.common;

import common.constant.Constant;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import core.driver.Browser;
import core.driver.DriverManager;

import java.time.Duration;
import java.util.*;

public class Utilities {

    public static void open(String url) {
        Browser.navigateTo(url);
    }

    public static void reload() {
        Browser.refresh();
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
        Browser.switchToWindow(tabs.getFirst());
    }

    public static void switchToAndOpened(String url) {
        Browser.openNewTab(url);
    }

    public static void switchToLastTab() {
        Set<String> windows = DriverManager.getDriver().getWindowHandles();
        String lastWindow = windows.toArray(new String[0])[windows.size() - 1];
        Browser.switchToWindow(lastWindow);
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
