package baritonemcp;

public final class Log {
    private static final String PREFIX = "[Baritone MCP] ";

    private Log() {
    }

    public static void info(String message) {
        System.out.println(PREFIX + message);
    }

    public static void warn(String message) {
        System.out.println(PREFIX + "WARN: " + message);
    }

    public static void error(String message, Throwable throwable) {
        System.out.println(PREFIX + "ERROR: " + message);
        if (throwable != null) {
            throwable.printStackTrace(System.out);
        }
    }
}
