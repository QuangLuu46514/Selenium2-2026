package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;


public class ProductDetailsPage extends GeneralPage {

	// Locators
	private static final Element _lblReview = new Element(Locator.css("a[href='#reviews']"));
	private static final Element _txtName = new Element(Locator.xpath("//input[@id='name']"));
	private static final Element _txtEmail = new Element(Locator.xpath("//input[@id='email']"));
	private static final Element _txtReview = new Element(Locator.xpath("//textarea[@id='review']"));
	private static final Element _btnSubmit = new Element(Locator.xpath("//button[@id='button-review']"));
	private static final Element _lblReviewSuccessMessage = new Element(Locator.xpath("//div[contains(@class,'alert-success')]//span"));

	// Methods

	public void enterName(String name) {
		_txtName.type(name);
	}

	public void enterEmail(String email) {
		_txtEmail.type(email);
	}

	public void enterReviewText(String reviewText) {
		_txtReview.type(reviewText);
	}

	public void clickSubmit() {
		_btnSubmit.click();
	}

	public void fillReviewInfo(String name, String email, String reviewText) {
		enterName(name);
		enterEmail(email);
		enterReviewText(reviewText);
		clickSubmit();
	}
	
	public boolean isWriteYourReviewDisplay() {
		_lblReview.waitUntilVisible();
		_txtName.waitUntilVisible();
		_txtEmail.waitUntilVisible();
		_txtReview.waitUntilVisible();
        return _lblReview.isDisplayed()
                && _txtName.isDisplayed()
                && _txtEmail.isDisplayed()
                && _txtReview.isDisplayed();
    }
	
	public boolean isReviewSuccessMessageDisplay() {
		_lblReviewSuccessMessage.waitUntilVisible();
		return _lblReviewSuccessMessage.isDisplayed();
	}
}
