package models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Claude-AI: A product with the "Sale" badge on the product list.
 * oldPrice is the crossed-out price, salePrice is the new (lower) price.
 */
@Getter
@AllArgsConstructor
@ToString
public class SaleProduct {
    private String name;
    private BigDecimal oldPrice;
    private BigDecimal salePrice;
}
