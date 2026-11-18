package constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * How the product list is displayed.
 */
@Getter
@AllArgsConstructor
public enum ViewMode {
    GRID("grid"),
    LIST("list");

    private final String value;
}
