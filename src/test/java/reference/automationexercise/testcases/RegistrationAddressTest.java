package reference.automationexercise.testcases;

import org.testng.Assert;
import org.testng.annotations.Test;

import core.driver.Browser;
import constant.Constant;
import reference.automationexercise.constant.AutomationExerciseConstant;
import reference.automationexercise.constant.Menu;
import core.report.ReportLog;
import reference.automationexercise.pageobjects.*;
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
			Browser.refresh();
		});
		ReportLog.step("Sign up with a unique email", () ->
				signUpPage = loginPage.signUp(AutomationExerciseConstant.FULL_NAME, email));
		ReportLog.step("Create an account with delivery address", () ->
				homePage = signUpPage.creatNewAccount(Constant.PASSWORD, AutomationExerciseConstant.FIRST_NAME,
						AutomationExerciseConstant.LAST_NAME, AutomationExerciseConstant.ADDRESS, AutomationExerciseConstant.COUNTRY, AutomationExerciseConstant.CITY,
						AutomationExerciseConstant.ZIP_CODE, AutomationExerciseConstant.MOBILE_PHONE));
		ReportLog.step("Add a product to cart and proceed to checkout", () -> {
			homePage.addProductToCart();
			viewCartPage = homePage.clickViewCart();
			viewCartPage.clickProceedToCheckout();
		});
		ReportLog.step("Verify delivery address", () ->
				Assert.assertEquals(checkoutPage.getDeliveryAddress(), AutomationExerciseConstant.ADDRESS, "The address is not matched"));
	}

}
