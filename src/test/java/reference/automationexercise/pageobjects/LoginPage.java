package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;


public class LoginPage extends GeneralPage {

	// Locators
	private static final Element _txtName = new Element(Locator.xpath("//form[@action='/signup']//input[@name='name']"));
	private static final Element _txtEmail = new Element(Locator.xpath("//form[@action='/signup']//input[@name='email']"));
	private static final Element _btnSignUp = new Element(Locator.xpath("//form[@action='/signup']//button[contains(text(), 'Signup')]"));

	// Methods
	public SignUpPage signUp(String name, String email) {
		_txtName.type(name);
		_txtEmail.type(email);
		_btnSignUp.click();
		return new SignUpPage();
	}
}
