package constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MainMenu {
    HOME("Home"),
    ABOUT_US("About Us"),
    SHOP("Shop"),
    OFFERS("Offers"),
    BLOG("Blog"),
    CONTACT_US("Contact US");

    private final String menu;

}
