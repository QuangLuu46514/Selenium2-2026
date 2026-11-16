package reference.automationexercise.pageobjects;

import core.element.Element;
import core.element.Locator;

import common.Random;
import core.driver.Browser;
import reference.automationexercise.constant.AutomationExerciseConstant;

public class HomePage extends GeneralPage{

	// String
	private static final String _productXpath = "//div[contains(@class,'productinfo')]//a[@data-product-id='%s']";

    // Locators
	private static final Element _btnViewCart = new Element(Locator.xpath("//div[contains(@class, 'modal-confirm')]//a[@href='/view_cart']"));
	private static final Element _products = new Element(Locator.xpath("//div[contains(@class,'features_items')]//div[contains(@class,'productinfo')]//a[contains(@class,'add-to-cart')]"));

	// Methods
	public HomePage open() {
		Browser.navigateTo(AutomationExerciseConstant.AUTOMATION_EXERCISE);
		return this;
	}

	public HomePage waitUntilLoaded() {
		_products.waitUntilVisible();
		return this;
	}

	public void addProductToCart() {
		waitUntilLoaded();
		var products = _products.findAll();
		String productId = products.get(Random.randomNumber(products.size()))
				.getAttribute("data-product-id");
		Element.dynamic(_productXpath, "Add product [%s] to cart", productId).click();
	}

	public ViewCartPage clickViewCart() {
		_btnViewCart.click();
		return new ViewCartPage();
	}

}
