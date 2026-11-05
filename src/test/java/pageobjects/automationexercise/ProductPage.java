package pageobjects.automationexercise;

import common.common.Utilities;
import common.common.Random;
import org.openqa.selenium.By;

public class ProductPage extends GeneralPage{
	
	// Variable
	private static final String _btnViewProduct = "//a[@href='/product_details/%s']";
	
	// Methods
	public void clickViewProduct(String index) {
		Utilities.click(Utilities.getLocatorElement(_btnViewProduct, index));
	}
	
	public void selectProduct(int indexRandom) {
		String indexStr = String.valueOf(indexRandom);
		clickViewProduct(indexStr);
	}

	public void selectRandomProduct() {
		By links = By.cssSelector(".features_items a[href^='/product_details/']");
		Utilities.waitForVisible(links);
		var products = Utilities.findElements(links);
		String href = products.get(Random.randomNumber(products.size())).getAttribute("href");
		String productId = href.substring(href.lastIndexOf('/') + 1);
		clickViewProduct(productId);
	}

}
