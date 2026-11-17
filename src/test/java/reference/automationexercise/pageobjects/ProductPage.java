package reference.automationexercise.pageobjects;

import common.Random;
import core.element.Element;
import core.element.Locator;

public class ProductPage extends GeneralPage{
	
	// Variable
	private static final String _btnViewProduct = "//a[@href='/product_details/%s']";
	
	// Methods
	public void clickViewProduct(String index) {
		Element.dynamic(_btnViewProduct, "View product [%s]", index).click();
	}
	
	public void selectProduct(int indexRandom) {
		String indexStr = String.valueOf(indexRandom);
		clickViewProduct(indexStr);
	}

	public void selectRandomProduct() {
		Element links = new Element(Locator.xpath("//div[contains(@class,'features_items')]//a[starts-with(@href,'/product_details/')]"));
		links.waitUntilVisible();
		var products = links.findAll();
		String href = products.get(Random.randomNumber(products.size())).getAttribute("href");
		String productId = href.substring(href.lastIndexOf('/') + 1);
		clickViewProduct(productId);
	}

}
