package models;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * One product line as shown in the list, the cart, the checkout or the order.
 * <p>Money uses BigDecimal, not double: double cannot store value like 0.1 exactly.
 * so 0.10 x 3 could become 0.30000000000 and the assert would fail.
 */
@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Product {
    private String name;
    private BigDecimal price;
    private int quantity;

}
