package utils;

import constant.Constant;
import constant.PaymentMethod;
import models.BillingInfo;

import static common.Random.randomNumber;
import static common.Random.randomString;

/**
 * Creates NEW test data on every call.
 *
 * <p>This is the opposite of "static final" data in a Constant class, which is created only once
 * for the whole run. With parallel tests every test must get its own email, otherwise two tests
 * try to register the same account.
 */

public final class DataFactory {

    /**
     * Example: qluuknguyen_1731345678901@mailinator.com
     */
    public static String randomEmail() {
        return "qluuknguyen" + System.currentTimeMillis() + "@" + Constant.MAIL_DOMAIN;
    }

    /**
     * A strong password, mixes upper case, lower case, digits and a symbol, 14 characters in total.
     * Example: Qluu&Knguyen12
     */
    public static String randomPassword() {
        return "Qluu&Knguyen" + randomNumber(10, 99);
    }

    /**
     * The site builds the username from the email: the part before @.
     */
    public static String usernameOf(String email) {
        return email.substring(0, email.indexOf('@'));
    }

    public static BillingInfo randomVnBillingInfo(String email) {
        return new BillingInfo(
                "qluu",
                "knguyen" + randomString(1, 5),
                Constant.DEFAULT_COUNTRY,
                randomNumber(100, 999) + " Test Street",
                "Ho Chi Minh",
                null,
                "10000",
                "08909" + randomNumber(1000, 9999),
                email);
    }

    public static BillingInfo randomUsBillingInfo(String email) {
        return new BillingInfo(
                "qluu",
                "knguyen" + randomString(1, 5),
                Constant.US_COUNTRY,
                randomNumber(100, 999) + " Test Street",
                "New York",
                "New York",
                "10001",
                "(212) 009-" + randomNumber(1000, 9999),
                email);
    }

    /**
     * Claude-AI: Picks one payment method at random: Direct bank transfer, Check payments or Cash on delivery.
     * PaymentMethod.values() returns all methods of the enum as an array,
     * randomNumber(3) returns 0, 1 or 2 - the index of one method in that array.
     */
    public static PaymentMethod randomPaymentMethod() {
        PaymentMethod[] methods = PaymentMethod.values();
        return methods[randomNumber(methods.length)];
    }
}
