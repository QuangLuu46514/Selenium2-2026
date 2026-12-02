package finalexam;

import constant.Constant;
import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import org.testng.annotations.Test;
import testarchitecttraining.MyAccountPage;
import testarchitecttraining.TestBase;

import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Claude-AI: FINAL EXAM (mock) - Login error handling.
 */
public class FinalLoginTest extends TestBase {
    private static final String WRONG_PASSWORD = "WrongPassword123!";

    @Test(description = "[FINAL] TC_11 - Verify error messages when users log in with invalid credentials")
    public void TC11() {

        // Claude-AI: define page objects and test data.
        // AtomicReference is a small "box" that keeps a value we get inside one step ( () -> {...} )
        // so we can use it in later steps. A normal local variable cannot be changed inside a lambda.
        MyAccountPage myAccountPage = new MyAccountPage();
        AtomicReference<Account> account = new AtomicReference<>();

        ReportLog.step("Precondition: Register an account, then log out", () -> {
            account.set(AccountFlow.registerAndAutoLogin());
            myAccountPage.logout();
            ReportLog.info("Registered and logged out: " + account.get().getEmail());
        });

        // ---- Case 1: blank username and blank password ----
        ReportLog.step("Step 1-2: Open My Account page, leave username and password blank, click Log in", () -> {
            myAccountPage.openLoginPage();
            myAccountPage.submitLogin("", "");
        });

        ReportLog.verify("Step 3: Verify error 'Username is required.'", () -> {
            String message = myAccountPage.getLoginErrorMessage();
            ReportLog.info("Actual error: " + message);
            assertTrue(message.contains(Constant.LOGIN_USERNAME_REQUIRED_MESSAGE),
                    "Error for blank username. Actual: " + message);
        });

        // ---- Case 2: valid email, blank password ----
        ReportLog.step("Step 4: Enter a valid email, leave password blank, click Log in", () -> {
            myAccountPage.openLoginPage();
            myAccountPage.submitLogin(account.get().getEmail(), "");
        });

        ReportLog.verify("Step 5: Verify error 'The password field is empty.'", () -> {
            String message = myAccountPage.getLoginErrorMessage();
            ReportLog.info("Actual error: " + message);
            assertTrue(message.contains(Constant.LOGIN_PASSWORD_EMPTY_MESSAGE),
                    "Error for blank password. Actual: " + message);
        });

        // ---- Case 3: valid email, wrong password ----
        ReportLog.step("Step 6: Enter a valid email and a wrong password, click Log in", () -> {
            myAccountPage.openLoginPage();
            myAccountPage.submitLogin(account.get().getEmail(), WRONG_PASSWORD);
        });

        ReportLog.verify("Step 7: Verify error 'The password you entered ... is incorrect.'", () -> {
            String message = myAccountPage.getLoginErrorMessage();
            String expected = String.format(Constant.LOGIN_WRONG_PASSWORD_MESSAGE, account.get().getEmail());
            ReportLog.info("Actual error: " + message);
            ReportLog.info("Expected to contain: " + expected);
            assertTrue(message.contains(expected), "Error for wrong password. Actual: " + message);
        });

        ReportLog.verify("Step 8: Verify the user is still NOT logged in", () -> {
            boolean loggedIn = myAccountPage.isLoggedIn();
            ReportLog.info("Logged in: " + loggedIn);
            assertFalse(loggedIn, "User should NOT be logged in with a wrong password");
        });

        ReportLog.assertAll();
    }
}
