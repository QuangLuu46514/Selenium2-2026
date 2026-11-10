package testcases.automationexercise;

import org.testng.Assert;
import org.testng.annotations.Test;

import common.common.Utilities;
import common.constant.Constant;
import common.constant.Menu;
import pageobjects.automationexercise.*;

public class ProductReviewTest extends TestBase {
	HomePage homePage = new HomePage();
	ProductPage productPage = new ProductPage();
	ProductDetailsPage productDetailsPage = new ProductDetailsPage();

	@Test
	public void TC01() {

		productPage = homePage.open().gotoPage(Menu.PRODUCTS);
		Utilities.reload();
		productPage.selectRandomProduct();

		Assert.assertTrue(productDetailsPage.isWriteYourReviewDisplay());

		productDetailsPage.fillReviewInfo(Constant.FULL_NAME, Constant.EMAIL_ADDRESS, Constant.REVIEW_TEXT);

		Assert.assertTrue(productDetailsPage.isReviewSuccessMessageDisplay());
	}
}
