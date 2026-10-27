package automationexercise;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import constant.Constant;
import org.testng.annotations.AfterMethod;

public class TestBase {
	@Parameters("browser")
	@BeforeMethod
	public void beforeMethod(@Optional("chrome") String browser) {

		String runBrowser = System.getProperty("browser", browser);

		if ("chrome".equalsIgnoreCase(runBrowser)) {
			Constant.WEBDRIVER = new ChromeDriver();
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--disable-popup-blocking");
			options.addArguments("--disable-infobars"); 
			options.addArguments("--start-maximized"); 
			options.addArguments("--incognito");
		} else if ("firefox".equalsIgnoreCase(runBrowser)) {
			Constant.WEBDRIVER = new FirefoxDriver();
		} else {
			throw new RuntimeException("Unsupported browser: " + runBrowser);
		}

		Constant.WEBDRIVER.manage().window().maximize();
	}

	@AfterMethod
	public void afterMethod() {
		Constant.WEBDRIVER.quit();
	}
}
