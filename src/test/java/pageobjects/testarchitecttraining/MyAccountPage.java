package testarchitecttraining;

import constant.Constant;
import core.common.constant.TimeoutConstants;
import core.driver.Browser;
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

    // ---- Claude-AI: Final exam mock (TC11, TC13) ----
    private final Element loginErrorMessage = new Element(Locator.xpath("//ul[contains(@class,'woocommerce-error')]/li"), "Login - Error message");
    private final Element addressesLink = new Element(Locator.xpath("//li[contains(@class,'woocommerce-MyAccount-navigation-link--edit-address')]//a"), "My Account - Addresses");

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

    // ---- Claude-AI: Final exam mock (TC11, TC13) ----

    /**
     * Claude-AI: Opens the My Account page by URL and waits for the Login form.
     * Opening the page again clears the error message of the last login attempt,
     * so the next check never reads an OLD error message.
     */
    public MyAccountPage openLoginPage() {
        Browser.navigateTo(Constant.MY_ACCOUNT_URL);
        return waitForLoginForm();
    }

    /**
     * Claude-AI: Fills the Login form and clicks Log in, but does NOT wait to be logged in.
     * Use it when the login is expected to FAIL (blank fields, wrong password).
     * For a normal login, use login() instead.
     */
    public MyAccountPage submitLogin(String usernameOrEmail, String password) {
        usernameTxt.type(usernameOrEmail);
        passwordTxt.type(password);
        loginBtn.click();
        return this;
    }

    /**
     * Claude-AI: Text of the red error box above the Login form,
     * e.g. "Error: Username is required."
     */
    public String getLoginErrorMessage() {
        return loginErrorMessage.waitUntilVisible().getText();
    }

    /**
     * Claude-AI: The Logout link is only shown when the user is logged in.
     * Waits a short time (2 seconds), never throws.
     */
    public boolean isLoggedIn() {
        return logoutLink.isDisplayed(Constant.QUICK_CHECK_TIMEOUT);
    }

    /**
     * Claude-AI: Clicks "Addresses" in the left navigation.
     */
    public AddressPage gotoAddresses() {
        addressesLink.click();
        return new AddressPage();
    }
}
