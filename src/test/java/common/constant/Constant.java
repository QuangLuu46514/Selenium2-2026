package constant;

import common.Random;

import java.time.Duration;

/**
 * Fixed values of the TestArchitect demo site
 * Random test data is NOT kept here - see utils.DataFactory.
 */
public class Constant {

    // ---- URLs ----
    public static final String GURREILLAMAIL_URL = "https://www.guerrillamail.com";
    public static final String BASE_URL = "https://demo.testarchitect.com/";
    /**
     * Opens a Mailinator public inbox directly. %s is the inbox name (the part of the email before @)
     */
    public static final String MAILINATOR_INBOX_URL = "https://www.mailinator.com/v4/public/inboxes.jsp?to=%s";

    // ---- Test Data ----
    public static final String MAIL_DOMAIN = "mailinator.com";
    public static final int MAX_PASSWORD_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final String PASSWORD = Random.randomString(MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH);
    public static final String DEPARTMENT_ELECTRONIC = "Electronic Components & Supplies";
    public static final String DEFAULT_COUNTRY = "Vietnam";
    public static final String US_COUNTRY = "United States (US)";
    public static final String STORE_COUNTRY = US_COUNTRY;

    // ---- Expected messages ----
    public static final String ORDER_RECEIVED_MESSAGE = "THANK YOU. YOUR ORDER HAS BEEN RECEIVED.";
    public static final String ACCOUNT_CREATED_EMAIL_SUBJECT = "Your TestArchitect Sample Website account has been created!";
    public static final String CLICK_TO_SET_PWD_MESSAGE = "Click here to set your new password.";

    // ---- Claude-AI: Final exam mock (TC11 - TC15) ----
    public static final String MY_ACCOUNT_URL = BASE_URL + "my-account/";
    public static final String LOGIN_USERNAME_REQUIRED_MESSAGE = "Username is required.";
    public static final String LOGIN_PASSWORD_EMPTY_MESSAGE = "The password field is empty.";
    /**
     * Claude-AI: %s is the email used to log in.
     */
    public static final String LOGIN_WRONG_PASSWORD_MESSAGE = "The password you entered for the email address %s is incorrect.";
    public static final String NO_PRODUCTS_FOUND_MESSAGE = "No products were found";
    public static final String ADDRESS_CHANGED_MESSAGE = "Address changed successfully.";

    // ---- Configuration ---- */
    public static final int TIMEOUT = 30;
    public static final int MAX_WAIT_TIMEOUT = 300;
    public static final int MAX_MAIL_CHECK_ATTEMPTS = 12;    //how many times to look for the mail.
    public static final Duration MAX_MAIL_CHECK_INTERVAL = Duration.ofSeconds(5); //how long each look waits.
    public static final Duration QUICK_CHECK_TIMEOUT = Duration.ofSeconds(2);    // store notice, department menu
    public static final Duration COOKIE_NOTICE_TIMEOUT = Duration.ofSeconds(5);  // cookie notice shows up late
    public static final Duration LOADER_APPEAR_TIMEOUT = Duration.ofSeconds(3);  // loader / overlay after an action
}
