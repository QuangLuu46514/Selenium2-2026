package testarchitecttraining;

import core.element.Element;
import utils.PriceUtils;

import java.math.BigDecimal;

public class OrderHistoryPage extends GeneralPage {
    private static final String ORDER_ROW = "//tr[contains(@class,'woocommerce-orders-table__row')]"
            + "[.//td[contains(@class,'order-number')]//a[normalize-space()='#%s']]";

    public String getOrderDate(String orderNumber) {
        return Element.dynamic(ORDER_ROW + "//time", "Order date for #%s", orderNumber).getText();
    }

    public BigDecimal getOrderTotal(String orderNumber) {
        String total = Element.dynamic(ORDER_ROW + "//td[contains(@class,'order-total')]",
                "Order total for #%s", orderNumber).getText();
        return PriceUtils.parse(total);
    }
}
