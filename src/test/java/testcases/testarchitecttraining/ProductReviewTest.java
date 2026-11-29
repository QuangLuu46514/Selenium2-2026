package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class ProductReviewTest extends TestBase {
    @Test(description = "TC_10 - Verify users can post a review")
    public void TC10() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        ProductDetailPage productDetailPage = new ProductDetailPage();
        int stars = 4;
        String comment = "Automated demo review " + UUID.randomUUID();
        AtomicInteger previousCount = new AtomicInteger();

        ReportLog.step("Step 1-2: Prepare a logged-in account", () -> {
            ReportLog.info("Step 1: Open the TestArchitect demo site");
            ReportLog.info("Step 2: Register a test account and log in");
            AccountFlow.registerAndAutoLogin();
        });

        ReportLog.step("Step 3-5: Open the product Reviews tab", () -> {
            ReportLog.info("Step 3: Open the Shop");
            myAccountPage.gotoShop();
            ReportLog.info("Step 4: Open the first product");
            shopPage.openProductDetails(1);
            ReportLog.info("Step 5: Open Reviews and record the current review count");
            productDetailPage.openReviews();
            previousCount.set(productDetailPage.getReviewCount());
        });

        ReportLog.step("Step 6: Submit a product review", () -> {
            ReportLog.info("Step 6: Submit a four-star review and reopen Reviews");
            productDetailPage.submitReview(stars, comment);
            productDetailPage.openReviews();
        });

        ReportLog.verify("Step 7: Verify the new review and review count", () -> {
            ReportLog.info("Step 7: Verify the review content, rating, and updated count");
            SoftAssert checks = new SoftAssert();
            checks.assertEquals(productDetailPage.getReviewRatings(comment), List.of("Rated " + stars + " out of 5"),
                    "Rating for the submitted review");
            checks.assertEquals(productDetailPage.getReviewCount(), previousCount.get() + 1, "Review count");
            checks.assertAll();
        });

        ReportLog.assertAll();
    }
}
