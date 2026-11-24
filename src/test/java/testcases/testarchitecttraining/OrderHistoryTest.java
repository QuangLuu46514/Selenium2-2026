package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.DataFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

public class OrderHistoryTest extends TestBase {
    @Test(description = "TC_05 - Verify orders appear in order history")
    public void TC05() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        OrderHistoryPage orderHistoryPage = new OrderHistoryPage();
        List<OrderInfo> expectedOrders = new ArrayList<>();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();

        ReportLog.step("Register and log in", () -> {
            Account account = AccountFlow.registerAndAutoLogin();
            billing.set(DataFactory.randomBillingInfo(account.getEmail()));
        });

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

        ReportLog.step("Open My Account and select Orders", () -> myAccountPage.gotoMyAccount().gotoOrders());
        for (OrderInfo expected : expectedOrders) {
            String number = expected.getNumber();
            ReportLog.verify("Verify order #" + number + " appears with the correct date and total", () -> {
                SoftAssert checks = new SoftAssert();
                checks.assertEquals(orderHistoryPage.getOrderDate(number).toLowerCase(Locale.ROOT),
                        expected.getDate().toLowerCase(Locale.ROOT), "Order date");
                checks.assertEquals(orderHistoryPage.getOrderTotal(number), expected.getTotal(), "Order total");
                checks.assertAll();
            });
        }

        ReportLog.assertAll();
    }
}
