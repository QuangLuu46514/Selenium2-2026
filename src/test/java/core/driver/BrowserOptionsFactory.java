package core.driver;

import core.config.DriverConfig;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;

public final class BrowserOptionsFactory {

    private BrowserOptionsFactory() {}

    public static MutableCapabilities buildOptions(
            DriverConfig config) {

        return switch (config.getBrowser()) {
            case CHROME -> buildChromeOptions(config);
            case EDGE -> buildEdgeOptions(config);
        };
    }

    private static ChromeOptions buildChromeOptions(
            DriverConfig config) {

        ChromeOptions options = new ChromeOptions();

        if (config.isChromeDisableNotifications()) {
            options.addArguments("--disable-notifications");
        }

        if (config.isHeadless()) {
            options.addArguments(
                    config.getChromeHeadlessArgument()
            );
        }

        return options;
    }

    private static EdgeOptions buildEdgeOptions(
            DriverConfig config) {

        EdgeOptions options = new EdgeOptions();

        if (config.isEdgeDisableNotifications()) {
            options.addArguments("--disable-notifications");
        }

        if (config.isHeadless()) {
            options.addArguments(
                    config.getEdgeHeadlessArgument()
            );
        }

        return options;
    }
}