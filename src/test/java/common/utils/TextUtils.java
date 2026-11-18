package utils;

public final class TextUtils {

    private TextUtils() {
    }

    public static String normalizeText(String text) {
        return text.replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }
}

