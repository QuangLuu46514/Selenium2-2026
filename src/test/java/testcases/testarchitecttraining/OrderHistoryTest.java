package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

public class OrderHistoryTest extends TestBase {
    @Test(description = "TC_05 - Verify orders appear in order history")
    public void TC05() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        OrderHistoryPage orderHistoryPage = new OrderHistoryPage();
        List<OrderInfo> expectedOrders = new ArrayList<>();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();

        ReportLog.step("Step 1: Prepare a logged-in account", () -> {
            ReportLog.info("Step 1: Register a test account and log in");
            Account account = AccountFlow.registerAndAutoLogin();
            billing.set(DataFactory.randomVnBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 2-3: Place two orders", () -> {
            ReportLog.info("Step 2: Place the first order");
            ReportLog.info("Step 3: Place the second order");

            for (int position = 1; position <= 2; position++) {
                int productPosition = position;
                ReportLog.step("Place order " + productPosition, () -> {
                    myAccountPage.gotoShop();
                    shopPage.addProductToCart(productPosition);
                    CheckoutPage checkoutPage = shopPage.gotoCart().proceedToCheckout();
                    checkoutPage.fillBillingDetails(billing.get());
                    expectedOrders.add(checkoutPage.placeOrder().getOrderInfo());
                });
            }
        });

        ReportLog.step("Step 4-5: Open order history", () -> {
            ReportLog.info("Step 4: Open My Account");
            orderReceivedPage.gotoMyAccount();

            ReportLog.info("Step 5: Click Orders in the left navigation");
            myAccountPage.gotoOrders();
        });

        ReportLog.verify("Step 6-7: Verify both orders in order history", () -> {
            SoftAssert checks = new SoftAssert();
            for (int index = 0; index < expectedOrders.size(); index++) {
                OrderInfo expected = expectedOrders.get(index);
                String number = expected.getNumber();
                ReportLog.info("Step " + (index + 6) + ": Verify the date and total for order #" + number);

                String actualDate = orderHistoryPage.getOrderDate(number);
                BigDecimal actualTotal = orderHistoryPage.getOrderTotal(number);
                ReportLog.info("Order #" + number + " date: actual " + actualDate + ", expected " + expected.getDate());
                ReportLog.info("Order #" + number + " total: actual " + actualTotal + ", expected " + expected.getTotal());

                checks.assertEquals(actualDate.toLowerCase(Locale.ROOT),
                        expected.getDate().toLowerCase(Locale.ROOT), "Date for order #" + number);
                checks.assertEquals(actualTotal, expected.getTotal(), "Total for order #" + number);
            }
            checks.assertAll();
        });

        ReportLog.assertAll();
    }
}
