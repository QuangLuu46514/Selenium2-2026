package core.driver;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WindowType;
import core.common.constant.TimeoutConstants;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Logger;

public final class Browser {

    private static final Logger log =
            Logger.getLogger(Browser.class.getName());

    private static final Duration PAGE_LOAD_TIMEOUT =
            TimeoutConstants.PAGE_LOAD_TIMEOUT;

    private static final Duration POLLING_INTERVAL =
            TimeoutConstants.POLLING_INTERVAL;

    private Browser() {
    }

    private static WebDriver driver() {
        return DriverManager.getDriver();
    }

    private static WebDriverWait wait(Duration timeout) {
        return new WebDriverWait(
                driver(), timeout, POLLING_INTERVAL
        );
    }

    public static void navigateTo(String url) {
        log.info("Navigate to " + url);

        driver().get(url);
        waitForPageLoaded();
    }

    public static String getCurrentUrl() {
        return driver().getCurrentUrl();
    }

    public static void waitForPageLoaded() {
        waitForPageLoaded(PAGE_LOAD_TIMEOUT);
    }

    public static void waitForPageLoaded(Duration timeout) {
        wait(timeout).until(webDriver ->
                "complete".equals(
                        ((JavascriptExecutor) webDriver)
                                .executeScript("return document.readyState")
                )
        );

        suppressAds();
    }

    public static String getTitle() {
        return driver().getTitle();
    }

    public static void maximize() {
        driver().manage().window().maximize();
    }

    public static void back() {
        driver().navigate().back();
        waitForPageLoaded();
    }

    public static void forward() {
        driver().navigate().forward();
        waitForPageLoaded();
    }

    public static void refresh() {
        driver().navigate().refresh();
        waitForPageLoaded();
    }

    public static Object executeScript(String script, Object... args) {
        return ((JavascriptExecutor) driver()).executeScript(script, args);
    }

    public static byte[] takeScreenshot() {
        return ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
    }

    public static void openNewTab(String url) {
        driver().switchTo().newWindow(WindowType.TAB);
        navigateTo(url);
    }

    public static void switchToWindow(String handle) {
        driver().switchTo().window(handle);
    }

    public static void suppressAds() {
        ((JavascriptExecutor) driver()).executeScript("""
                if (!document.getElementById('automation-hide-ads')) {
                    const style = document.createElement('style');
                    style.id = 'automation-hide-ads';
                    style.textContent = `
                        iframe[id^="aswift_"],
                        iframe[id^="google_ads_iframe"],
                        iframe[title="Advertisement"],
                        ins.adsbygoogle,
                        div[id^="aswift_"],
                        div[id^="google_ads_iframe"] {
                            display: none !important;
                            pointer-events: none !important;
                        }
                    `;
                    document.documentElement.appendChild(style);
                }
                """);
    }
}
