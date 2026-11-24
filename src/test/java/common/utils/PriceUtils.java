package utils;

import models.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Convert price texts of the site into numbers.
 */
public class PriceUtils {
    /**
     * Finds amounts such as $111.00 or $1,111.00 inside a longer text.
     */
    private static final Pattern AMOUNT = Pattern.compile("\\$\\s*([\\d,]+(?:\\.\\d+)?)");

    /**
     * Returns the LAST amound in the text, with 2 decimals.
     * <p> There are some products on sale show "$1,999.00 $1,000.00"
     * (old price > sale price). Thus, the amount user wants is the last "$..." in the text.
     */
    public static BigDecimal parse(String text) {
        Matcher matcher = AMOUNT.matcher(text);
        String amount = null;
        while (matcher.find()) {
            amount = matcher.group(1);
        }
        if (amount == null) {
            throw new IllegalArgumentException("No price found in the text: '" + text + "'");
        }
        return new BigDecimal(amount.replace(",", "")).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Finds the quantity next to "×", e.g. "1 × $290.00" (mini cart) or "× 1" (checkout).
     */
    private static final Pattern QUANTITY = Pattern.compile("(\\d+)\\s*\u00D7|\u00D7\\s*(\\d+)");

    /**
     * Return the quantity in the miniCart order. E.g., "1 x $290.00" > return int 1.
     */
    public static int parseQuantity(String text) {
        Matcher matcher = QUANTITY.matcher(text.replace('\u00a0', ' '));
        if (!matcher.find()) {
            throw new IllegalArgumentException("No quantity found in text: '" + text + "'");
        }
        return Integer.parseInt(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
    }

    /**
     * Total price of a list of products: sum of (price x quantity) of every product.
     */
    public static BigDecimal totalOf(List<Product> products) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity()));
            total = total.add(lineTotal);
        }
        return total;
    }

}
