package pageobjects.guerrillamail;

import core.element.Element;
import core.element.Locator;

import common.common.Utilities;
import common.constant.Constant;
import common.constant.MailType;


public class GurreillamailPage {

    // Locators
	private final Element _btnEdit = new Element(Locator.xpath("//span[@id='inbox-id']"));
	private final Element _txtEmail = new Element(Locator.xpath("//span[@id='inbox-id']//input"));
	private final Element _btnSet = new Element(Locator.xpath("//button[@class='save button small']"));
	private final Element _linkConfirmEmail = new Element(Locator.xpath("//div[@class='email_body']//a"));

	// Methods
	public void setAnEmail(String email) {
		_btnEdit.click();
		_txtEmail.type(email);
		_btnSet.click();
	}

	public void waitAndClickConfirmEmail(MailType mailType) {
		Utilities.reload();
        // Variables
        String _lblMailType = "//tbody[@id='email_list']/tr//td[contains(normalize-space(), '%s')]";
        Element mailLocator = Element.dynamic(_lblMailType, "Email [%s]", mailType.getText());

		long endTime = System.currentTimeMillis() + (Constant.MAX_WAIT_TIMEOUT * 1000);

		while (System.currentTimeMillis() < endTime) {

			Utilities.reload();

			if (mailLocator.exists()) {
				mailLocator.click();
				break;
			}
		}

		_linkConfirmEmail.waitUntilVisible();
		_linkConfirmEmail.click();
	}

	public void activeAccount(String email) {
		String mailName = email.split("@")[0];
		Utilities.switchToAndOpened(Constant.GURREILLAMAIL_URL);
		setAnEmail(mailName);
		waitAndClickConfirmEmail(MailType.CONFIRM_ACCOUNT);
		Utilities.switchToLastTab();
	}

	public void confirmResetPassword() {
		Utilities.switchToAndOpened(Constant.GURREILLAMAIL_URL);
		waitAndClickConfirmEmail(MailType.RESET_PASSWORD);
		Utilities.switchToLastTab();
	}

}
