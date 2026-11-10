package testcases.automationexercise;

import org.testng.Assert;
import org.testng.annotations.Test;

import common.common.Utilities;
import common.constant.Constant;
import common.constant.Menu;
import pageobjects.automationexercise.*;
import java.util.UUID;

public class RegistrationAddressTest extends TestBase{
	HomePage homePage = new HomePage();
	LoginPage loginPage = new LoginPage();
	SignUpPage signUpPage = new SignUpPage();
	ViewCartPage viewCartPage = new ViewCartPage();
	CheckoutPage checkoutPage = new CheckoutPage();
	
	@Test
	public void TC02() {
		String email = "name_" + UUID.randomUUID() + "@gmail.com";

		loginPage = homePage.open().gotoPage(Menu.SIGNUP_LOGIN);
		Utilities.reload();
		signUpPage = loginPage.signUp(Constant.FULL_NAME, email);
		homePage = signUpPage.creatNewAccount(Constant.PASSWORD, Constant.FIRST_NAME, Constant.LAST_NAME, Constant.ADDRESS, Constant.COUNTRY, Constant.CITY, Constant.ZIP_CODE, Constant.MOBILE_PHONE);
		homePage.addProductToCart();
		viewCartPage = homePage.clickViewCart();
		viewCartPage.clickProceedToCheckout();
		Assert.assertEquals(checkoutPage.getDeliveryAddress(), Constant.ADDRESS, "The address is not matched");
	}

}
