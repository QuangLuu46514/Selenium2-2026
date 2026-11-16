package testarchitecttraining;

import core.element.Element;
import core.element.Locator;

/**
 * Not logged in: it shows the Login form and the Register form.
 * Logged in: it shows the left navigation (Dashboard, Orders, ..., Logout).
 */

public class MyAccountPage extends GeneralPage {
    // ---- Elements ----
    private final Element usernameTxt = new Element(Locator.id("username"), "Login - Username or email");
    private final Element passwordTxt = new Element(Locator.id("password"), "Login - Password");
    private final Element loginBtn = new Element(Locator.xpath("//button[@name='login']"), "Login - Log in button");
    private final Element registerEmailTxt = new Element(Locator.id("reg_email"), "Register - Email address");
    private final Element registerBtn = new Element(Locator.xpath("//button[@name='register']"), "Register - Register button");
    private final Element logoutLink = new Element(Locator.css("li.woocommerce-MyAccount-navigation-link--customer-logout a"), "My Account - Logout link");

    // ---- Methods ----

    /**
     * Register a new account. The site logs the new user in right way.
     * so after this method, the browser is already logged in.
     * @param email
     * @return
     */
    public MyAccountPage register(String email) {
        registerEmailTxt.type(email);
        registerBtn.click();
        logoutLink.waitUntilVisible();
        return this;
    }

}
