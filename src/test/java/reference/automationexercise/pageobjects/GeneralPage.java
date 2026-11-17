package reference.automationexercise.pageobjects;

import core.element.Element;
import reference.automationexercise.constant.Menu;

public class GeneralPage {

	// Variables
	public static final String _menu = "//li/a[contains(normalize-space(.), '%s')]";

	// Methods
	public void gotoTab(Menu menu) {
		Element.dynamic(_menu, "Menu [%s]", menu.getText()).click();
	}

	@SuppressWarnings("unchecked")
	public <T extends GeneralPage> T gotoPage(Menu menu) {

		gotoTab(menu);

        return switch (menu) {
            case HOME -> (T) new HomePage();
            case PRODUCTS -> (T) new ProductPage();
            case SIGNUP_LOGIN -> (T) new LoginPage();
            default -> throw new RuntimeException("Unsupported menu: " + menu);
        };
	}
}
