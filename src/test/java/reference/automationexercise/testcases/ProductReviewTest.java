package reference.automationexercise.testcases;

import org.testng.Assert;
import org.testng.annotations.Test;

import core.driver.Browser;
import reference.automationexercise.constant.AutomationExerciseConstant;
import reference.automationexercise.constant.Menu;
import core.report.ReportLog;
import reference.automationexercise.pageobjects.*;

public class ProductReviewTest extends TestBase {
	HomePage homePage = new HomePage();
	ProductPage productPage = new ProductPage();
	ProductDetailsPage productDetailsPage = new ProductDetailsPage();

	@Test(description = "Verify product review functionality")
	public void TC01() {

		ReportLog.step("Open products page", () -> {
			productPage = homePage.open().gotoPage(Menu.PRODUCTS);
			Browser.refresh();
		});
		ReportLog.step("Select a product and verify review form", () -> {
			productPage.selectRandomProduct();
			Assert.assertTrue(productDetailsPage.isWriteYourReviewDisplay(), "Review form is not displayed");
		});
		ReportLog.step("Submit a product review", () ->
				productDetailsPage.fillReviewInfo(AutomationExerciseConstant.FULL_NAME, AutomationExerciseConstant.EMAIL_ADDRESS, AutomationExerciseConstant.REVIEW_TEXT));
		ReportLog.step("Verify review success message", () ->
				Assert.assertTrue(productDetailsPage.isReviewSuccessMessageDisplay(), "Review success message is not displayed"));
	}
}
