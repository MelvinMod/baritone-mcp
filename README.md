# Baritone MCP

A local MCP (Model Context Protocol) server embedded in the Baritone Fabric mod for Minecraft 26.3. It lets an AI agent execute Baritone commands and read or change gameplay settings while Minecraft is running.

The server uses the JDK's built-in HTTP server and Gson. No extra runtime dependencies are required.

## Build

Requirements: Java 21 or newer.

```bash
./gradlew build
```

The merged mod jar is written to:

```text
build/libs/baritone-fabric-26.3-mcp.jar
```

The build takes the original `libs/baritone-fabric-26.3.jar`, keeps all of its classes, assets, mixins, and the nested nether-pathfinder jar, and adds the MCP classes and a merged `fabric.mod.json`. The mod ID stays `baritone`, so the original Baritone jar must not be present at the same time.

## Install

The jar is already installed in:

- `/home/melvinsgjr/.local/share/PrismLauncher/instances/26.3 + VR/minecraft/mods/baritone-fabric-26.3-mcp.jar`
- `/home/melvinsgjr/.minecraft/mods/baritone-fabric-26.3-mcp.jar`

The original jar was moved to:

```text
/home/melvinsgjr/baritone-mcp-backup/baritone-fabric-26.3.jar.20261201-134623
```

To install manually, put `baritone-fabric-26.3-mcp.jar` in the instance's `mods` folder and remove any other Baritone jar.

## Configuration

On first launch the mod creates:

```text
<game directory>/config/baritone-mcp.json
```

Default contents:

```json
{
  "enabled": true,
  "host": "127.0.0.1",
  "port": 8080,
  "requestTimeoutSeconds": 30
}
```

- `enabled`: set to `false` to disable the server without removing the mod.
- `host`: keep `127.0.0.1` unless remote access is intentionally required.
- `port`: HTTP port.
- `requestTimeoutSeconds`: default maximum wait for the Minecraft main thread.

The enabled flag, host, and port can be overridden with the system properties `baritone.mcp.enabled`, `baritone.mcp.host`, and `baritone.mcp.port`.

The server starts automatically when the Minecraft client initializes. Look for this line in the game log:

```text
Baritone MCP listening on http://127.0.0.1:8080/mcp
```

## Endpoints

- `POST http://127.0.0.1:8080/mcp`: MCP Streamable HTTP endpoint.
- `GET http://127.0.0.1:8080/sse`: legacy MCP SSE stream.
- `POST http://127.0.0.1:8080/message?sessionId=...`: legacy MCP message endpoint.
- `GET http://127.0.0.1:8080/health`: health and initialization status.

The server speaks JSON-RPC 2.0 and supports `initialize`, `tools/list`, `tools/call`, `ping`, and the usual empty `resources/list` and `prompts/list` responses. Both JSON and SSE responses are supported for Streamable HTTP.

## MCP client example

For clients with native HTTP MCP support:

```json
{
  "mcpServers": {
    "baritone": {
      "type": "http",
      "url": "http://127.0.0.1:8080/mcp"
    }
  }
}
```

For clients that only support stdio, bridge through `mcp-remote`:

```json
{
  "mcpServers": {
    "baritone": {
      "command": "npx",
      "args": ["-y", "mcp-remote", "http://127.0.0.1:8080/mcp"]
    }
  }
}
```

Some clients use `"transport": "streamable-http"` or `"transport": "sse"` instead of `"type": "http"`. Use the form your client documents.

## Tools

### `execute_command`

Executes a Baritone command on the Minecraft main thread. The command is passed without the chat prefix.

Examples: `goto 100 64 -200`, `mine diamond_ore`, `farm`, `build`, `follow Steve`, `explore 500`, `stop`.

The Baritone `set`, `settings`, `reset`, `modified`, and `mod` commands are disabled over MCP so the setting policy cannot be bypassed. Use `get_settings` and `set_setting` for the exposed gameplay settings.

### `get_status`

Returns whether the player is in a world, position, health, dimension, whether pathing is active, the current goal, estimated ticks to the goal, the active Baritone process, and a few key settings.

### `get_settings`

Lists the exposed gameplay settings with their current value, type, and a short description where available. Pass `names` to request specific settings.

### `set_setting`

Changes one exposed setting and saves it to Baritone's `settings.txt`.

Examples:

```json
{"name": "allowBreak", "value": false}
{"name": "maxFallHeightNoWater", "value": 3}
{"name": "allowPlace", "value": true}
{"name": "autoTool", "value": false}
```

Lists can be passed as JSON arrays, maps as JSON objects, and vectors as three-element arrays.

### `list_commands`

Returns every Baritone command with its aliases, short description, and help text.

## Setting policy

Only gameplay-behavior settings are exposed. The allowlist is explicit and a denylist rejects visual, camera, chat, rendering, and anti-cheat settings. The Baritone commands that read or change settings directly are blocked so the policy cannot be bypassed through `execute_command`.

Excluded settings include `smoothLook`, `freeLook`, `legitMine`, `antiCheatCompatibility`, `renderGoal`, `renderPath`, `chatControl`, path and goal rendering colors, selection rendering, notifications, and chat prefixes. Attempting to read or set anything outside the allowlist returns an error.

## Security

The server binds to `127.0.0.1` by default and has no authentication. Anyone who can reach the port can execute Baritone commands and change exposed settings. Do not bind it to a public interface unless you understand the risk.

## Project layout

- `src/main/java/baritonemcp/`: MCP server, JSON-RPC handling, tool definitions, setting policy, and the reflection bridge to Baritone and Minecraft.
- `src/main/resources/fabric.mod.json`: merged mod metadata with the client entrypoint.
- `libs/baritone-fabric-26.3.jar`: original Baritone jar used as the merge base.
- `libs/fabric-loader-0.20.1.jar`, `libs/gson-2.14.0.jar`: compile-only dependencies.
- `baritone/`: original decompiled sources, kept for reference.
