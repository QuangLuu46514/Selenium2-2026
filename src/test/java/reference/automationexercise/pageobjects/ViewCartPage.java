package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;


public class ViewCartPage extends GeneralPage{
	
	// Locators
	private static final Element _btnProceedToCheckout = new Element(Locator.xpath("//a[contains(@class, 'check_out')]"));
	
	
	// Methods
	public void clickProceedToCheckout() {
		_btnProceedToCheckout.click();
	}
}
