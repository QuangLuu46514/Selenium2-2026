package automationexercise;

import org.testng.Assert;
import org.testng.annotations.Test;

import common.Random;
import common.Utilities;
import constant.Constant;
import constant.Menu;

public class ProductReviewTest extends TestBase {
	HomePage homePage = new HomePage();
	ProductPage productPage = new ProductPage();
	ProductDetailsPage productDetailsPage = new ProductDetailsPage();

	@Test
	public void TC01() {

		productPage = homePage.open().gotoPage(Menu.PRODUCTS);
		Utilities.reload();
		int indexRandom = Random.randomNumber(Constant.MIN_INDEX_PRODUCT, Constant.MAX_INDEX_PRODUCT);
		productPage.selectProduct(indexRandom);

		Assert.assertTrue(productDetailsPage.isWriteYourReviewDisplay());

		productDetailsPage.fillReviewInfo(Constant.FULL_NAME, Constant.EMAIL_ADDRESS, Constant.REVIEW_TEXT);

		Assert.assertTrue(productDetailsPage.isReviewSuccessMessageDisplay());
	}
}
