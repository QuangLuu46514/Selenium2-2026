package models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * The summary of a placed order, retrieve from the "Order received" page.
 */

@Getter
@AllArgsConstructor
public class OrderInfo {
    private String number;
    private String date;
    private BigDecimal total;
    private String paymentMethod;
}
