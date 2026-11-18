package testarchitecttraining;

import core.element.Element;
import core.element.Locator;

public class CartPage extends GeneralPage {

    private final Element proceedToCheckoutButton = new Element(
            Locator.xpath("//a[normalize-space(text())='Proceed to checkout']"), "Cart - Proceed to checkout button");

    public CheckoutPage proceedToCheckout() {
        proceedToCheckoutButton.click();
        return new CheckoutPage();
    }
}
