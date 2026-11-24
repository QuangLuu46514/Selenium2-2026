package core.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import core.utils.ScreenshotUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to simplify logging test steps, statuses, and details into ExtentReports.
 * Manages thread-safe hierarchical step nodes for parallel test execution.
 */

public class ReportLog {

    // ThreadLocal tracks the current active step node for the executing thread
    private static final ThreadLocal<ExtentTest> CURRENT_STEP_NODE = new ThreadLocal<>();

    // Failed verify steps of the current test (one list per thread, safe for parallel run)
    private static final ThreadLocal<List<String>> FAILED_VERIFICATION = ThreadLocal.withInitial(ArrayList::new);

    /**
     * Executes a block of code inside a hierarchical major step (Node)
     * without duplicating logs and automatically handles context cleanup.
     *
     * @param stepName The name of the major step.
     * @param action   The action block (Lambda) to execute.
     */
    public static void step(String stepName, Runnable action) {
        ExtentTest parentTest = ExtentTestManager.getTest();
        if (parentTest == null) {
            action.run();
            return;
        }

        // Create a sub-node under the current test
        ExtentTest previousStep = CURRENT_STEP_NODE.get();
        ExtentTest stepNode = (previousStep == null ? parentTest : previousStep).createNode(stepName);
        CURRENT_STEP_NODE.set(stepNode);

        try {
            action.run();
            // Automatically mark the node as passed if no exception occurs
            stepNode.pass(MarkupHelper.createLabel("STEP PASSED", ExtentColor.GREEN));
        } catch (Throwable e) {
            stepNode.fail(MarkupHelper.createLabel("STEP FAILED", ExtentColor.RED));
            if (e instanceof AssertionError) {
                stepNode.fail(e.getMessage());
            } else {
                stepNode.fail(e);
            }

            // Take the screenshot right when the step fails, attach it to this step node.
            if (previousStep == null) {
                ScreenshotUtils.capture(stepName).ifPresent(path ->
                        stepNode.fail("Screenshot", MediaEntityBuilder.createScreenCaptureFromPath(path).build()));
            }
            throw e;
        } finally {
            if (previousStep == null) {
                CURRENT_STEP_NODE.remove(); // Clear ThreadLocal context
            } else {
                CURRENT_STEP_NODE.set(previousStep); // Back to the parent step
            }
        }
    }

    /**
     * Like step(), but when an ASSERTION fails the step is marked FAILED
     * and the test keeps going. Call ReportLog.assertAll() at the end of the test.
     * Other errors (element not found, timeout,...) still stop the test.
     */
    public static void verify(String stepName, Runnable check) {
        try {
            step(stepName, check);      // step() marks the node FAILED, then re-throws
        } catch (AssertionError e) {
            FAILED_VERIFICATION.get().add(stepName + " -> " + e.getMessage());
        }
    }

    /**
     * Fails the test if any verify() step failed.
     */
    public static void assertAll() {
        List<String> failures = new ArrayList<>(FAILED_VERIFICATION.get());
        FAILED_VERIFICATION.remove();
        if (!failures.isEmpty()) {
            throw new AssertionError(failures.size() + " verify step(s) failed:\n" + String.join("\n", failures));
        }
    }

    /**
     * Clears old failures, called when a new test starts.
     */
    public static void clearVerification() {
        FAILED_VERIFICATION.remove();
    }

    /**
     * Determines the active logging target (prefers current step node, falls back to main test).
     */
    private static ExtentTest getActiveTarget() {
        return CURRENT_STEP_NODE.get() != null ? CURRENT_STEP_NODE.get() : ExtentTestManager.getTest();
    }

    /**
     * Writes an info line into the current step (or the test when no step is open).
     */
    public static void info(String message) {
        ExtentTest target = getActiveTarget();
        if (target != null) {
            target.info(message);
        }
    }

    private ReportLog() {
        // Prevent instantiation of utility class
    }
}
