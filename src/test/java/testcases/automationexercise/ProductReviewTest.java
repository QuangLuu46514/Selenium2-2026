package testcases.automationexercise;

import org.testng.Assert;
import org.testng.annotations.Test;

import common.common.Utilities;
import common.constant.Constant;
import common.constant.Menu;
import core.report.ReportLog;
import pageobjects.automationexercise.*;

public class ProductReviewTest extends TestBase {
	HomePage homePage = new HomePage();
	ProductPage productPage = new ProductPage();
	ProductDetailsPage productDetailsPage = new ProductDetailsPage();

	@Test(description = "Verify product review functionality")
	public void TC01() {

		ReportLog.step("Open products page", () -> {
			productPage = homePage.open().gotoPage(Menu.PRODUCTS);
			Utilities.reload();
		});
		ReportLog.step("Select a product and verify review form", () -> {
			productPage.selectRandomProduct();
			Assert.assertTrue(productDetailsPage.isWriteYourReviewDisplay(), "Review form is not displayed");
		});
		ReportLog.step("Submit a product review", () ->
				productDetailsPage.fillReviewInfo(Constant.FULL_NAME, Constant.EMAIL_ADDRESS, Constant.REVIEW_TEXT));
		ReportLog.step("Verify review success message", () ->
				Assert.assertTrue(productDetailsPage.isReviewSuccessMessageDisplay(), "Review success message is not displayed"));
	}
}
