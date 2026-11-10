package pageobjects.automationexercise;

import org.openqa.selenium.By;

import common.common.Random;
import common.common.Utilities;
import common.constant.Constant;

public class HomePage extends GeneralPage{

	// String
	private static final String _productXpath = "//div[contains(@class,'productinfo')]//a[@data-product-id='%s']";

    // Locators
	private static final By _btnViewCart = By.xpath("//div[contains(@class, 'modal-confirm')]//a[@href='/view_cart']");
	private static final By _products = By.cssSelector(".features_items .productinfo a.add-to-cart");

	// Methods
	public HomePage open() {
		Utilities.open(Constant.AUTOMATION_EXERCISE);
		return this;
	}

	public HomePage waitUntilLoaded() {
		Utilities.waitForVisible(_products);
		return this;
	}

	public void addProductToCart() {
		waitUntilLoaded();
		var products = Utilities.findElements(_products);
		String productId = products.get(Random.randomNumber(products.size()))
				.getAttribute("data-product-id");
		Utilities.click(Utilities.getLocatorElement(_productXpath, productId));
	}

	public ViewCartPage clickViewCart() {
		Utilities.click(_btnViewCart);
		return new ViewCartPage();
	}

}
