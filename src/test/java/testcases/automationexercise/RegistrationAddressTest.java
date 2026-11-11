package testcases.automationexercise;

import org.testng.Assert;
import org.testng.annotations.Test;

import common.common.Utilities;
import common.constant.Constant;
import common.constant.Menu;
import core.report.ReportLog;
import pageobjects.automationexercise.*;
import java.util.UUID;

public class RegistrationAddressTest extends TestBase{
	HomePage homePage = new HomePage();
	LoginPage loginPage = new LoginPage();
	SignUpPage signUpPage = new SignUpPage();
	ViewCartPage viewCartPage = new ViewCartPage();
	CheckoutPage checkoutPage = new CheckoutPage();
	
	@Test(description = "Verify registered address is used for delivery at checkout")
	public void TC02() {
		String email = "name_" + UUID.randomUUID() + "@gmail.com";

		ReportLog.step("Open signup page", () -> {
			loginPage = homePage.open().gotoPage(Menu.SIGNUP_LOGIN);
			Utilities.reload();
		});
		ReportLog.step("Sign up with a unique email", () ->
				signUpPage = loginPage.signUp(Constant.FULL_NAME, email));
		ReportLog.step("Create an account with delivery address", () ->
				homePage = signUpPage.creatNewAccount(Constant.PASSWORD, Constant.FIRST_NAME,
						Constant.LAST_NAME, Constant.ADDRESS, Constant.COUNTRY, Constant.CITY,
						Constant.ZIP_CODE, Constant.MOBILE_PHONE));
		ReportLog.step("Add a product to cart and proceed to checkout", () -> {
			homePage.addProductToCart();
			viewCartPage = homePage.clickViewCart();
			viewCartPage.clickProceedToCheckout();
		});
		ReportLog.step("Verify delivery address", () ->
				Assert.assertEquals(checkoutPage.getDeliveryAddress(), Constant.ADDRESS, "The address is not matched"));
	}

}
