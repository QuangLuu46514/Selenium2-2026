package testarchitecttraining;

import core.report.ReportLog;
import flows.AccountFlow;
import models.Account;
import models.BillingInfo;
import models.OrderInfo;
import org.testng.annotations.Test;
import utils.DataFactory;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

import static assertions.OrderAssert.assertOrderHistoryDetails;

public class OrderHistoryTest extends TestBase {
    @Test(description = "TC_05 - Verify orders appear in order history")
    public void TC05() {
        MyAccountPage myAccountPage = new MyAccountPage();
        ProductListPage shopPage = new ProductListPage();
        OrderReceivedPage orderReceivedPage = new OrderReceivedPage();
        OrderHistoryPage orderHistoryPage = new OrderHistoryPage();
        AtomicReference<OrderInfo> firstOrder = new AtomicReference<>();
        AtomicReference<OrderInfo> secondOrder = new AtomicReference<>();
        AtomicReference<BillingInfo> billing = new AtomicReference<>();

        ReportLog.step("Step 1: Prepare a logged-in account", () -> {
            ReportLog.info("Step 1: Register a test account and log in");
            Account account = AccountFlow.registerAndAutoLogin();
            billing.set(DataFactory.randomVnBillingInfo(account.getEmail()));
        });

        ReportLog.step("Step 2: Place the first order", () -> {
            ReportLog.info("Step 2: Open the Shop from My Account and add the first product");
            myAccountPage.gotoShop();
            shopPage.addProductToCart(1);
            CheckoutPage checkoutPage = shopPage.gotoCart().proceedToCheckout();
            checkoutPage.fillBillingDetails(billing.get());
            firstOrder.set(checkoutPage.placeOrder().getOrderInfo());
        });

        ReportLog.step("Step 3: Place the second order", () -> {
            ReportLog.info("Step 3: Open the Shop from Order Received and add the second product");
            orderReceivedPage.gotoShop();
            shopPage.addProductToCart(2);
            CheckoutPage checkoutPage = shopPage.gotoCart().proceedToCheckout();
            checkoutPage.fillBillingDetails(billing.get());
            secondOrder.set(checkoutPage.placeOrder().getOrderInfo());
        });

        ReportLog.step("Step 4-5: Open order history", () -> {
            ReportLog.info("Step 4: Open My Account");
            orderReceivedPage.gotoMyAccount();

            ReportLog.info("Step 5: Click Orders in the left navigation");
            myAccountPage.gotoOrders();
        });

        ReportLog.verify("Step 6: Verify the first order in order history", () -> {
            OrderInfo expected = firstOrder.get();
            String number = expected.getNumber();
            ReportLog.info("Step 6: Verify the date and total for order #" + number);
            String actualDate = orderHistoryPage.getOrderDate(number);
            BigDecimal actualTotal = orderHistoryPage.getOrderTotal(number);
            assertOrderHistoryDetails(actualDate, actualTotal, expected);
        });

        ReportLog.verify("Step 7: Verify the second order in order history", () -> {
            OrderInfo expected = secondOrder.get();
            String number = expected.getNumber();
            ReportLog.info("Step 7: Verify the date and total for order #" + number);
            String actualDate = orderHistoryPage.getOrderDate(number);
            BigDecimal actualTotal = orderHistoryPage.getOrderTotal(number);
            assertOrderHistoryDetails(actualDate, actualTotal, expected);
        });

        ReportLog.assertAll();
    }
}
