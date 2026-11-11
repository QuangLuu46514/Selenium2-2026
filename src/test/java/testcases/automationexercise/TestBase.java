package testcases.automationexercise;

import core.driver.DriverManager;
import core.listeners.TestListener;
import org.testng.annotations.*;
import java.lang.reflect.Method;

@Listeners(TestListener.class)
public class TestBase {
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(
            @Optional("chrome") String browser,
            Method method) {

        DriverManager.initDriver(browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {
        DriverManager.quitDriver();
    }
}
