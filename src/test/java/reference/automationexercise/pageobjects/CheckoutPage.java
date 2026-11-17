package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;

public class CheckoutPage extends GeneralPage {

	// Locators
	private static final Element _deliveryAddress = new Element(Locator.xpath("//ul[@id='address_delivery']//li[contains(@class, 'address_address2') and normalize-space(.) != '']"));

	// Methods
	public String getDeliveryAddress() {
		return _deliveryAddress.getText();
	}
	
}

