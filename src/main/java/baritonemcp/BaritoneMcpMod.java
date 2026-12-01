package baritonemcp;

import net.fabricmc.api.ClientModInitializer;

public final class BaritoneMcpMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        McpServer.INSTANCE.start();
    }
}
