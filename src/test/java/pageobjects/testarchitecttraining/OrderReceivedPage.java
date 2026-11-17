package testarchitecttraining;

import core.common.constant.TimeoutConstants;
import core.element.Element;
import core.element.Locator;
import lombok.extern.slf4j.Slf4j;
import models.Product;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class OrderReceivedPage extends GeneralPage {
    // ---- Locators ----
    private static final String ORDER_ROWS = "//table[contains(@class,'woocommerce-table--order-details')]//tr[contains(@class,'order_item')]";
    private static final String ORDER_ROW = "(" + ORDER_ROWS + ")[%s]";
    private static final String ROW_NAME = ORDER_ROW + "//td[contains(@class,'product-name')]";
    private static final String ROW_QUANTITY = ORDER_ROW + "//strong[contains(@class,'product-quantity')]";
    private static final String ROW_TOTAL = ORDER_ROW + "//td[contains(@class,'product-total')]";


    // ---- Elements ----
    private final Element thankYouMsg = new Element(Locator.xpath("//p[contains(@class,'woocommerce-thankyou-order-received')]"), "Order received message");
    private final Element orderRows = new Element(Locator.xpath(ORDER_ROWS), "Order details rows");
    private final Element billingAddress = new Element(Locator.xpath("//section[contains(@class,'woocommerce-customer-details')]//address"), "Order billing address");

    // ---- Methods ----
    public OrderReceivedPage waitUntilLoaded() {
        log.info("Wait until Order Placed loaded");
        thankYouMsg.waitUntilVisible(TimeoutConstants.PAGE_LOAD_TIMEOUT);
        return this;
    }

    public String getMessage() {
        return thankYouMsg.getText().trim();
    }

    public int getProductCount() {
        return orderRows.count();
    }

    public List<Product> getProducts() {
        List<Product> products = new ArrayList<>();
        for (int row = 1; row <= getProductCount(); row++) {
            String nameAndQuantity = Element.dynamic(ROW_NAME, "Order details name of row %s", row).getText();
            String quantityText = Element.dynamic(ROW_QUANTITY, "Order details quantity of row %s", row).getText();
            String lineTotalText = Element.dynamic(ROW_TOTAL, "Order details total of row %s", row).getText();
            BigDecimal lineTotal = PriceUtils.parse(lineTotalText);
            // Cut the quantity part off the name cell to keep only the name.
            String name = nameAndQuantity.replace(quantityText, "").replace('\u00a0', ' ').trim();
            int quantity = PriceUtils.parseQuantity(quantityText);
            // The cell shows the total of the line, so: unit price = line total / quantity
            BigDecimal price = lineTotal.divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
            products.add(new Product(name, price, quantity));
        }
        return products;
    }

    public String getBillingAddressText() {
        return billingAddress.getText();
    }
}
