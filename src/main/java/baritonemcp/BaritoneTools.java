package baritonemcp;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BaritoneTools {
    private BaritoneTools() {
    }

    public static JsonArray toolDefinitions() {
        JsonArray tools = new JsonArray();
        tools.add(tool("execute_command", "Execute a Baritone command on the Minecraft main thread. Examples: goto 100 64 -200, mine diamond_ore, farm, build, follow PlayerName, explore 500, stop. The set, settings, reset, and modified commands are disabled; use get_settings and set_setting instead.", commandSchema()));
        tools.add(tool("get_status", "Get the current Baritone and player state, including pathing, goal, active process, coordinates, health, dimension, and key gameplay settings.", emptySchema()));
        tools.add(tool("get_settings", "List the gameplay-behavior Baritone settings exposed to MCP. Visual, camera, chat, rendering, and anti-cheat settings are never exposed.", settingsSchema()));
        tools.add(tool("set_setting", "Change one exposed gameplay-behavior Baritone setting. The value is parsed by Baritone and saved to settings.txt.", setSettingSchema()));
        tools.add(tool("list_commands", "List every Baritone command with its aliases, short description, and help text.", emptySchema()));
        return tools;
    }

    public static JsonObject call(String name, JsonObject arguments) throws Exception {
        long timeout = Math.max(1000L, Math.min(120000L, McpConfig.current().timeoutMillis()));
        if (arguments.has("timeoutSeconds")) {
            timeout = Math.max(1, Math.min(120, Json.integer(arguments, "timeoutSeconds", 30))) * 1000L;
        }
        return switch (name) {
            case "execute_command" -> {
                String command = Json.string(arguments, "command", "").trim();
                if (command.isEmpty()) {
                    throw new IllegalArgumentException("command is required");
                }
                yield BaritoneBridge.execute(command, timeout);
            }
            case "get_status" -> BaritoneBridge.status(timeout);
            case "get_settings" -> {
                JsonArray names = Json.array(arguments, "names");
                yield BaritoneBridge.settings(names, timeout);
            }
            case "set_setting" -> {
                String setting = Json.string(arguments, "name", "").trim();
                if (setting.isEmpty()) {
                    throw new IllegalArgumentException("name is required");
                }
                JsonElement value = arguments.get("value");
                if (value == null) {
                    throw new IllegalArgumentException("value is required");
                }
                yield BaritoneBridge.setSetting(setting, toSettingValue(value), timeout);
            }
            case "list_commands" -> BaritoneBridge.commands(timeout);
            default -> throw new IllegalArgumentException("Unknown tool: " + name);
        };
    }

    private static String toSettingValue(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            throw new IllegalArgumentException("value cannot be null");
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return Boolean.toString(primitive.getAsBoolean());
            }
            if (primitive.isNumber()) {
                double number = primitive.getAsDouble();
                if (Double.isFinite(number) && number == Math.rint(number)) {
                    return Long.toString((long) number);
                }
                return primitive.getAsString();
            }
            return primitive.getAsString();
        }
        if (element.isJsonArray()) {
            List<String> parts = new ArrayList<>();
            for (JsonElement child : element.getAsJsonArray()) {
                parts.add(toSettingValue(child));
            }
            return String.join(",", parts);
        }
        if (element.isJsonObject()) {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                parts.add(entry.getKey() + "->" + toSettingValue(entry.getValue()));
            }
            return String.join(",", parts);
        }
        throw new IllegalArgumentException("Unsupported setting value");
    }

    private static JsonObject tool(String name, String description, JsonObject schema) {
        JsonObject tool = new JsonObject();
        tool.addProperty("name", name);
        tool.addProperty("description", description);
        tool.add("inputSchema", schema);
        return tool;
    }

    private static JsonObject emptySchema() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.add("properties", new JsonObject());
        schema.addProperty("additionalProperties", false);
        return schema;
    }

    private static JsonObject commandSchema() {
        JsonObject properties = new JsonObject();
        JsonObject command = new JsonObject();
        command.addProperty("type", "string");
        command.addProperty("description", "Baritone command without the chat prefix, for example goto 100 64 -200, mine diamond_ore, farm, build, follow Steve, explore 500, or stop.");
        properties.add("command", command);
        JsonObject timeout = timeoutSchema();
        properties.add("timeoutSeconds", timeout);
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.add("properties", properties);
        JsonArray required = new JsonArray();
        required.add("command");
        schema.add("required", required);
        schema.addProperty("additionalProperties", false);
        return schema;
    }

    private static JsonObject settingsSchema() {
        JsonObject properties = new JsonObject();
        JsonObject names = new JsonObject();
        names.addProperty("type", "array");
        JsonObject items = new JsonObject();
        items.addProperty("type", "string");
        names.add("items", items);
        names.addProperty("description", "Optional setting names to return. Omit to return every exposed setting.");
        properties.add("names", names);
        properties.add("timeoutSeconds", timeoutSchema());
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.add("properties", properties);
        schema.addProperty("additionalProperties", false);
        return schema;
    }

    private static JsonObject setSettingSchema() {
        JsonObject properties = new JsonObject();
        JsonObject name = new JsonObject();
        name.addProperty("type", "string");
        name.addProperty("description", "Setting name, case-insensitive, for example allowBreak, allowPlace, maxFallHeightNoWater, or autoTool.");
        properties.add("name", name);
        JsonObject value = new JsonObject();
        JsonArray types = new JsonArray();
        types.add("string");
        types.add("number");
        types.add("boolean");
        types.add("array");
        types.add("object");
        value.add("type", types);
        value.addProperty("description", "New value. Lists may be arrays, maps may be objects, and vectors may be arrays of three numbers.");
        properties.add("value", value);
        properties.add("timeoutSeconds", timeoutSchema());
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.add("properties", properties);
        JsonArray required = new JsonArray();
        required.add("name");
        required.add("value");
        schema.add("required", required);
        schema.addProperty("additionalProperties", false);
        return schema;
    }

    private static JsonObject timeoutSchema() {
        JsonObject timeout = new JsonObject();
        timeout.addProperty("type", "integer");
        timeout.addProperty("minimum", 1);
        timeout.addProperty("maximum", 120);
        timeout.addProperty("default", 30);
        timeout.addProperty("description", "Maximum seconds to wait for the Minecraft main thread.");
        return timeout;
    }
}
