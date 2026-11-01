package core.driver;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Logger;

public final class Browser {

    private static final Logger log =
            Logger.getLogger(Browser.class.getName());

    private static final Duration PAGE_LOAD_TIMEOUT =
            Duration.ofSeconds(30);

    private static final Duration POLLING_INTERVAL =
            Duration.ofMillis(500);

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