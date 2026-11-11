package core.report;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;

public final class ReportLog {

    private static final ThreadLocal<ExtentTest> CURRENT_STEP_NODE = new ThreadLocal<>();

    public static void step(String stepName, Runnable action) {
        ExtentTest parentTest = ExtentTestManager.getTest();
        if (parentTest == null) {
            action.run();
            return;
        }

        ExtentTest previousStep = CURRENT_STEP_NODE.get();
        ExtentTest stepNode = (previousStep == null ? parentTest : previousStep).createNode(stepName);
        CURRENT_STEP_NODE.set(stepNode);

        try {
            action.run();
            stepNode.pass(MarkupHelper.createLabel("STEP PASSED", ExtentColor.GREEN));
        } catch (Throwable e) {
            stepNode.fail(MarkupHelper.createLabel("STEP FAILED: " + stepName, ExtentColor.RED));
            stepNode.fail(e);
            throw e;
        } finally {
            if (previousStep == null) {
                CURRENT_STEP_NODE.remove();
            } else {
                CURRENT_STEP_NODE.set(previousStep);
            }
        }
    }

    private static ExtentTest getActiveTarget() {
        return CURRENT_STEP_NODE.get() != null ? CURRENT_STEP_NODE.get() : ExtentTestManager.getTest();
    }

    public static void info(String message) {
        ExtentTest target = getActiveTarget();
        if (target != null) {
            target.info(message);
        }
    }

    private ReportLog() {
    }
}
