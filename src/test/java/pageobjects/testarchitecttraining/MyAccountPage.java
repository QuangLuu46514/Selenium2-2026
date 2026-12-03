package testarchitecttraining;

import core.common.constant.TimeoutConstants;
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
    private final Element logoutLink = new Element(Locator.xpath("//li[contains(@class,'woocommerce-MyAccount-navigation-link--customer-logout')]//a"), "My Account - Logout link");
    private final Element ordersLink = new Element(Locator.css(".woocommerce-MyAccount-navigation-link--orders a"), "My Account - Orders");
    private final Element newPasswordTxt = new Element(Locator.id("password_1"), "Set password - New password");
    private final Element confirmPasswordTxt = new Element(Locator.id("password_2"), "Set password - Re-enter new password");
    private final Element savePasswordBtn = new Element(Locator.xpath("//form[contains(@class,'lost_reset_password')]//button[@type='submit']"),
            "Set password - Save button");

    // ---- Methods ----

    public OrderHistoryPage gotoOrders() {
        ordersLink.click();
        return new OrderHistoryPage();
    }

    /**
     * Register a new account. The site logs the new user in right way.
     * so after this method, the browser is already logged in.
     *
     * @param email
     * @return
     */
    public MyAccountPage register(String email) {
        registerEmailTxt.type(email);
        registerBtn.click();
        logoutLink.waitUntilVisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return this;
    }

    /**
     * Click Logout in the left navigation and waits for the Login form.
     */
    public MyAccountPage logout() {
        logoutLink.click();
        return waitForLoginForm();
    }

    /**
     * Wait until the Login form is shown.
     */
    public MyAccountPage waitForLoginForm() {
        usernameTxt.waitUntilVisible();
        return this;
    }

    /**
     * Set the new password by typing twice (type new one and confirm second).
     */
    public MyAccountPage setPassword(String password) {
        newPasswordTxt.type(password);
        confirmPasswordTxt.type(password);
        savePasswordBtn.click();
        return waitForLoginForm();
    }

    /**
     * Login
     */
    public MyAccountPage login(String usernameOrEmail, String password) {
        usernameTxt.type(usernameOrEmail);
        passwordTxt.type(password);
        loginBtn.click();
        logoutLink.waitUntilVisible();
        return this;
    }

}
