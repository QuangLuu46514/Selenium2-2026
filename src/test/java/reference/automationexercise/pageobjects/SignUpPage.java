package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;

import reference.automationexercise.constant.CreateAccountFields;

public class SignUpPage extends GeneralPage {

	// Variables
	private static final String _txtFields = "//input[@id='%s']";
	private static final String _country = "//select[@id='%s']";

	// Locators
	private static final Element _btnCreateAccount = new Element(Locator.xpath("//button[contains(text(), 'Create Account')]"));
	private static final Element _accountCreated = new Element(Locator.xpath("//h2[normalize-space(.)='Account Created!']"));
	private static final Element _btnContinue = new Element(Locator.css("a[data-qa='continue-button']"));

	// Methods

	public HomePage creatNewAccount(String password,
			String firstName, String lastName, String
			address, String country, String city, String zipCode,
			int mobilePhone) {
		field(CreateAccountFields.PASSWORD).type(password);
		field(CreateAccountFields.FIRST_NAME).type(firstName);
		field(CreateAccountFields.LAST_NAME).type(lastName);
		field(CreateAccountFields.ADDRESS).type(address);
		Element.dynamic(_country, "Country [%s]", CreateAccountFields.COUNTRY.getText()).selectByVisibleText(country);
		field(CreateAccountFields.STATE).type(city);
		field(CreateAccountFields.CITY).type(city);
		field(CreateAccountFields.ZIPCODE).type(zipCode);
		field(CreateAccountFields.MOBILE_NUMBER).type(String.valueOf(mobilePhone));
		_btnCreateAccount.click();
		_accountCreated.waitUntilVisible();
		_btnContinue.click();
		return new HomePage().waitUntilLoaded();
	}

	private Element field(CreateAccountFields field) {
		return Element.dynamic(_txtFields, "Account field [%s]", field.getText());
	}

}
