package mailinator;

import constant.Constant;
import core.driver.Browser;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import testarchitecttraining.MyAccountPage;

@Slf4j
/**
 * Mailinator is more than a temporary email address (https://www.mailinator.com/v4/public/inboxes.jsp)
 */
public class MailinatorPage {

    // ---- Locators ----
    private static final String MAIL_SUBJECT_CELL = "//table[contains(@class,'jambo_table')]//tr[starts-with(@id,'row_')]/td[normalize-space()='%s']";

    // ---- Elements ----
    private final Element linksTab = new Element(Locator.id("pills-links-tab"), "Mailinator - LINKS tab");
    private final Element setPasswordLink = new Element(Locator.xpath("//tr//td[normalize-space()='" + Constant.CLICK_TO_SET_PWD_MESSAGE + "']/following-sibling::td/a"),
            "Mailinator - Set your new password link");

    // ---- Methods ----

    /**
     * Open the inbox in a NEW tab and stays on that tab.
     */
    public MailinatorPage openInboxInNewTab(String inboxName) {
        Browser.openNewTab(String.format(Constant.MAILINATOR_INBOX_URL, inboxName));
        return this;
    }

    /**
     * Wait for the "account has been created" mail and opens it.
     * The mail can take a little while to arrive, so look for it, and if it is not there,
     * refresh the inbox and look again (at most MAX_MAIL_CHECK_ATTEMPTS times, 60 seconds in total).
     */
    public MailinatorPage openAccountCreatedMail() {
        Element mail = Element.dynamic(MAIL_SUBJECT_CELL, "Mail [%s]", Constant.ACCOUNT_CREATED_EMAIL_SUBJECT);
        for (int count = 1; count <= Constant.MAX_MAIL_CHECK_ATTEMPTS; count++) {
            if (mail.isDisplayed(Constant.MAX_MAIL_CHECK_INTERVAL)) {
                mail.click();
                return this;
            }
            log.info("Mail not arrived yet ({}/{} attempts), refreshing the inbox", count, Constant.MAX_MAIL_CHECK_ATTEMPTS);
            Browser.refresh();
        }
        throw new IllegalStateException("The mail '" + Constant.ACCOUNT_CREATED_EMAIL_SUBJECT + "' did NOT arrive in the inbox after "
                + Constant.MAX_MAIL_CHECK_ATTEMPTS + " attempts.");
    }

    /**
     * Open the LINKS tab and clicks the "set your new password" link.
     */
    public MyAccountPage clickSetPasswordLink() {
        linksTab.click();
        setPasswordLink.waitUntilVisible().click();
        Browser.switchToLastWindow();
        return new MyAccountPage();
    }
}
