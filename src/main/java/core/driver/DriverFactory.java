package core.driver;

import core.enums.BrowserType;
import core.config.DriverConfig;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(
            DriverConfig driverConfig) {

        MutableCapabilities options =
                BrowserOptionsFactory.buildOptions(driverConfig);

        return switch (driverConfig.getRunMode()) {
            case LOCAL -> createLocal(
                    driverConfig.getBrowser(), options
            );

            case REMOTE -> createRemote(
                    driverConfig.getRemoteUrl(), options
            );
        };
    }

    private static WebDriver createLocal(
            BrowserType browser,
            MutableCapabilities options) {

        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
        };
    }

    private static WebDriver createRemote(
            String remoteUrl,
            MutableCapabilities options) {

        try {
            return new RemoteWebDriver(
                    URI.create(remoteUrl).toURL(), options
            );

        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid Selenium Grid URL: " + remoteUrl, e
            );
        }
    }
}
