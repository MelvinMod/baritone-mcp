package baritonemcp;

import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class McpConfig {
    private static volatile McpConfig current;

    public boolean enabled = true;
    public String host = "127.0.0.1";
    public int port = 8080;
    public int requestTimeoutSeconds = 30;

    public static McpConfig current() {
        McpConfig local = current;
        return local == null ? new McpConfig() : local;
    }

    public static McpConfig load() {
        McpConfig config = new McpConfig();
        Path path = FabricLoader.getInstance().getConfigDir().resolve("baritone-mcp.json");
        try {
            if (Files.exists(path)) {
                JsonObject object = Json.parseObject(Files.readString(path));
                config.enabled = Json.bool(object, "enabled", config.enabled);
                config.host = Json.string(object, "host", config.host);
                config.port = Json.integer(object, "port", config.port);
                config.requestTimeoutSeconds = Json.integer(object, "requestTimeoutSeconds", config.requestTimeoutSeconds);
            } else {
                Files.createDirectories(path.getParent());
                JsonObject object = new JsonObject();
                object.addProperty("enabled", config.enabled);
                object.addProperty("host", config.host);
                object.addProperty("port", config.port);
                object.addProperty("requestTimeoutSeconds", config.requestTimeoutSeconds);
                Files.writeString(path, Json.GSON.toJson(object));
            }
        } catch (Exception exception) {
            Log.warn("Unable to read MCP config: " + exception.getMessage());
        }
        config.applyOverrides();
        config.sanitize();
        current = config;
        return config;
    }

    private void applyOverrides() {
        String value = System.getProperty("baritone.mcp.enabled");
        if (value != null) {
            enabled = Boolean.parseBoolean(value);
        }
        value = System.getProperty("baritone.mcp.host");
        if (value != null && !value.isBlank()) {
            host = value;
        }
        value = System.getProperty("baritone.mcp.port");
        if (value != null) {
            try {
                port = Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                Log.warn("Invalid baritone.mcp.port value: " + value);
            }
        }
    }

    private void sanitize() {
        if (host == null || host.isBlank()) {
            host = "127.0.0.1";
        }
        if (port < 1 || port > 65535) {
            port = 8080;
        }
        if (requestTimeoutSeconds < 1) {
            requestTimeoutSeconds = 30;
        }
    }

    public long timeoutMillis() {
        return requestTimeoutSeconds * 1000L;
    }
}
