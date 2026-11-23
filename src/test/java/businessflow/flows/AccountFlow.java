package flows;

import constant.Constant;
import core.driver.Browser;
import core.report.ReportLog;
import mailinator.MailinatorPage;
import models.Account;
import testarchitecttraining.HomePage;
import testarchitecttraining.MyAccountPage;
import utils.DataFactory;

/**
 * Account steps that many tests need.
 * A "business flow" joins steps of several pages into one action with a business meaning.
 *
 * <p>Two ways to get a logged in user:
 * * <ul>
 * *   <li>registerAndAutoLogin(): register only - the site logs the new user in by itself. Fast.</li>
 * *   <li>registerAndLoginWithPassword(): register, set a password from the mail, then log in
 * *       with that password. Slower, but it really does "Login with valid credentials".</li>
 * * </ul>
 */
public class AccountFlow {
    /**
     * Opens the site and registers a brand new account. The site logs the new user in right away,
     * so when this method returns, the browser is on My Account, logged in.
     */

    public static Account registerAndAutoLogin() {
        String email = DataFactory.randomEmail();
        ReportLog.info("Register and auto-login with email: " + email);
        new HomePage().open().gotoMyAccount().register(email);
        return new Account(email, DataFactory.usernameOf(email), null);
    }

    /**
     * The LONG way: register > set a new password from the activate mail > login with that password.
     * When this method returns, there is only ONE tab left, on My Account, and logged in.
     */
    public static Account registerAndLoginWithPassword() {
        String email = DataFactory.randomEmail();
        String username = DataFactory.usernameOf(email);
        String password = DataFactory.randomPassword();

        ReportLog.info("Register and login with email: " + email);

        // Tab 1: TA Demo - My Account page: Register > Log out.
        ReportLog.info("Register and login with email: " + email);
        new HomePage().open().gotoMyAccount().register(email).logout();
        ReportLog.info("Registered and logged out. Mailinator inbox: " + String.format(Constant.MAILINATOR_INBOX_URL, username));

        // Tab 2: Mailinator page: Wait for activate email > click link to set password.
        MailinatorPage mailinatorPage = new MailinatorPage().openInboxInNewTab(username);
        mailinatorPage.openAccountCreatedMail();
        MyAccountPage myAccountPage = mailinatorPage.clickSetPasswordLink();

        // Tab 3:  TA Demo - My Account page: set new password and login.
        myAccountPage.setPassword(password);
        ReportLog.info("Password set from the activation mail");

        //.Close tab 1 and tab 2, then go back to the only tab left.
        Browser.switchToWindow(0);  // Tab 1
        Browser.closeCurrentWindow();
        Browser.switchToWindow(0);  // Old tab 2 is now the first tab
        Browser.closeCurrentWindow();
        Browser.switchToWindow(0);  // Old tab 3 is the only tab left

        //.Login with the new password.
        myAccountPage.login(email, password);
        ReportLog.info("Logged in as " + username);

        return new Account(email, username, password);

    }
}
