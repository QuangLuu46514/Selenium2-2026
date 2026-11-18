package testarchitecttraining;

import constant.Constant;
import core.driver.Browser;

public class HomePage extends GeneralPage {
    public HomePage open() {
        Browser.navigateTo(Constant.BASE_URL);
        dismissNotices();
        return this;
    }
}
