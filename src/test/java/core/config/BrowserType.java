package core.config;

public enum BrowserType {
    CHROME,
    EDGE;

    public static BrowserType from(String value) {
        return BrowserType.valueOf(
                value.trim().toUpperCase()
        );
    }

}
