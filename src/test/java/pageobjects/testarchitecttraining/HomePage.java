package testarchitecttraining;

import constant.Constant;
import core.driver.Browser;
import core.report.ReportLog;

public class HomePage extends GeneralPage {
    public HomePage open() {
        ReportLog.info("Navigate to " + Constant.BASE_URL);
        Browser.navigateTo(Constant.BASE_URL);
        dismissNotices();
        return this;
    }
}
