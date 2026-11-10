package core.driver;

import core.enums.BrowserType;
import core.config.DriverConfig;

import org.openqa.selenium.WebDriver;

import java.util.logging.Logger;

public final class DriverManager {

    private static final Logger log =
            Logger.getLogger(DriverManager.class.getName());

    private static final ThreadLocal<WebDriver> DRIVER =
            new ThreadLocal<>();

    private DriverManager() {
    }

    public static void initDriver(String browser) {
        if(DRIVER.get() != null) {
            throw new IllegalStateException(
                    "WebDriver is already initialized for thread '"
                            + Thread.currentThread().getName()
                            + "'. Call DriverManager.quitDriver() before initializing again."
            );
        }

        DriverConfig driverConfig = new DriverConfig();

        if (browser != null && !browser.isBlank()) {
            driverConfig.setBrowser(BrowserType.from(browser));
        }

        WebDriver driver =
                DriverFactory.createDriver(driverConfig);

        DRIVER.set(driver);


    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();

        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver is not initialized for thread '"
                            + Thread.currentThread().getName()
                            + "'. Call DriverManager.initDriver() first."
            );
        }

        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();

        if (driver == null) {
            return;
        }

        try {
            driver.quit();

            log.info(
                    "Driver quit on thread "
                            + Thread.currentThread().getName()
            );

        } catch (Exception e) {
            log.warning(
                    "Error while quitting driver: "
                            + e.getMessage()
            );

        } finally {
            DRIVER.remove();
        }
    }
}
