package core.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DriverConfig {

    private static final String CONFIG_FILE = "config.properties";

    private final Properties properties;
    private final RunMode runMode;
    private BrowserType browser;

    public DriverConfig() {
        properties = loadProperties();

        this.runMode = RunMode.from(
                getProperty("run.mode", "local")
        );

        this.browser = BrowserType.from(
                getProperty("browser", "chrome")
        );
    }

    private Properties loadProperties() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Config not found: " + CONFIG_FILE
                );
            }

            Properties props = new Properties();
            props.load(input);
            return props;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load " + CONFIG_FILE, e
            );
        }
    }

    private String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public RunMode getRunMode() {
        return runMode;
    }

    public BrowserType getBrowser() {
        return browser;
    }

    public void setBrowser(BrowserType browser) {
        this.browser = browser;
    }

    public boolean isHeadless() {
        return Boolean.parseBoolean(
                getProperty("browser.headless", "false")
        );
    }

    public String getRemoteUrl() {
        return getProperty(
                "run.remote.url",
                "http://localhost:4444/wd/hub"
        );
    }

    public boolean isChromeDisableNotifications() {
        return Boolean.parseBoolean(
                getProperty(
                        "browser.chrome.disable-notifications", "true"
                )
        );
    }

    public String getChromeHeadlessArgument() {
        return getProperty(
                "browser.chrome.headless-argument",
                "--headless=new"
        );
    }

    public boolean isFirefoxDisableNotifications() {
        return Boolean.parseBoolean(
                getProperty(
                        "browser.firefox.disable-notifications", "true"
                )
        );
    }

    public String getFirefoxHeadlessArgument() {
        return getProperty(
                "browser.firefox.headless-argument",
                "-headless"
        );
    }

    public boolean isEdgeDisableNotifications() {
        return Boolean.parseBoolean(
                getProperty(
                        "browser.edge.disable-notifications", "false"
                )
        );
    }

    public String getEdgeHeadlessArgument() {
        return getProperty(
                "browser.edge.headless-argument",
                "--headless=new"
        );
    }
}