package core.config;

public enum RunMode {
    LOCAL,
    REMOTE;

    public static RunMode from(String value) {
        return RunMode.valueOf(
                value.trim().toUpperCase()
        );
    }
}

