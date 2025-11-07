package de.delinkedde.redstoneItemClearBungee.listener;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import de.delinkedde.redstoneItemClearBungee.RedstoneItemClearBungee;
import de.delinkedde.redstoneItemClearBungee.manager.ServerManager;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

/**
 * Listens for plugin messages from backend servers
 * Handles server registration, unregistration, and heartbeats
 */
public class PluginMessageListener implements Listener {

    private final RedstoneItemClearBungee plugin;
    private final ServerManager serverManager;

    public PluginMessageListener(RedstoneItemClearBungee plugin, ServerManager serverManager) {
        this.plugin = plugin;
        this.serverManager = serverManager;
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        String channel = event.getTag();

        // Only handle our channels
        if (!channel.startsWith("redstone:")) {
            return;
        }

        ByteArrayDataInput in = ByteStreams.newDataInput(event.getData());

        String serverName = null;
        String serverId = null;
        String bungeeName = null;
        try {
            serverName = in.readUTF();
            try { serverId = in.readUTF(); } catch (Exception ignored) {}
        } catch (Exception ignored) {}

        if (serverName == null || serverName.isEmpty()) {
            try {
                if (event.getSender() instanceof net.md_5.bungee.api.connection.Server) {
                    net.md_5.bungee.api.connection.Server srv = (net.md_5.bungee.api.connection.Server) event.getSender();
                    serverName = srv.getInfo().getName();
                    bungeeName = serverName;
                }
            } catch (Exception ignored) {}
        }

        if (serverName == null || serverName.isEmpty()) {
            plugin.getLogger().warning("Plugin message received without server name; ignoring (channel=" + channel + ")");
            return;
        }

        try {
            switch (channel) {
                case "redstone:register":
                    // Also register mapping for Bungee's server name if different
                    if (bungeeName != null && !bungeeName.isEmpty() && !bungeeName.equals(serverName)) {
                        if (serverManager.isServerMonitored(bungeeName)) {
                            serverManager.registerServer(bungeeName, serverId);
                        }
                    }
                    handleRegister(serverName, serverId);
                    break;

                case "redstone:unregister":
                    handleUnregister(serverName);
                    break;

                case "redstone:heartbeat":
                    handleHeartbeat(serverName);
                    break;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error handling plugin message: " + e.getMessage());
        }
    }

    /**
     * Handle server registration
     */
    private void handleRegister(String serverName, String serverId) {

        // Check if monitoring is enabled for this server
        if (!serverManager.isServerMonitored(serverName)) {
            plugin.getLogger().info("Server " + serverName + " tried to register but is not in monitored list");
            return;
        }

        serverManager.registerServer(serverName, serverId);
    }

    /**
     * Handle server unregistration
     */
    private void handleUnregister(String serverName) {
        serverManager.unregisterServer(serverName);
    }

    /**
     * Handle heartbeat
     */
    private void handleHeartbeat(String serverName) {
        serverManager.updateHeartbeat(serverName);
    }
}
