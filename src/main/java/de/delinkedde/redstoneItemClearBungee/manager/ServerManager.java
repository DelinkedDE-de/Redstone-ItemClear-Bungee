package de.delinkedde.redstoneItemClearBungee.manager;

import de.delinkedde.redstoneItemClearBungee.RedstoneItemClearBungee;
import net.md_5.bungee.api.config.ServerInfo;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages registered backend servers with Redstone-ItemClear plugin
 */
public class ServerManager {

    private final RedstoneItemClearBungee plugin;
    private final Map<String, Long> registeredServers = new ConcurrentHashMap<>();
    private final Map<String, Long> lastHeartbeat = new ConcurrentHashMap<>();
    private final Map<String, String> serverNameToId = new ConcurrentHashMap<>();

    public ServerManager(RedstoneItemClearBungee plugin) {
        this.plugin = plugin;

        // Start heartbeat checker
        plugin.getProxy().getScheduler().schedule(plugin, this::checkHeartbeats, 30, 30, java.util.concurrent.TimeUnit.SECONDS);
    }

    /**
     * Register a backend server
     */
    public void registerServer(String serverName) {
        if (!registeredServers.containsKey(serverName)) {
            registeredServers.put(serverName, System.currentTimeMillis());
            lastHeartbeat.put(serverName, System.currentTimeMillis());
            plugin.getLogger().info("✓ Backend-Server registriert: " + serverName);
        }
    }

    /**
     * Register a backend server with optional backend serverId mapping.
     */
    public void registerServer(String serverName, String serverId) {
        registerServer(serverName);
        if (serverId != null && !serverId.isEmpty()) {
            serverNameToId.put(serverName, serverId);
        }
    }

    /**
     * Unregister a backend server
     */
    public void unregisterServer(String serverName) {
        if (registeredServers.remove(serverName) != null) {
            lastHeartbeat.remove(serverName);
            plugin.getLogger().info("✗ Backend-Server deregistriert: " + serverName);
        }
    }

    /**
     * Update heartbeat for a server
     */
    public void updateHeartbeat(String serverName) {
        if (registeredServers.containsKey(serverName)) {
            lastHeartbeat.put(serverName, System.currentTimeMillis());
        } else {
            // Auto-register if heartbeat received
            registerServer(serverName);
        }
    }

    /**
     * Check for timed-out servers
     */
    private void checkHeartbeats() {
        long now = System.currentTimeMillis();
        long timeout = plugin.getConfiguration().getInt("server-discovery.heartbeat-timeout", 120) * 1000L;

        List<String> timedOut = new ArrayList<>();

        for (Map.Entry<String, Long> entry : lastHeartbeat.entrySet()) {
            if (now - entry.getValue() > timeout) {
                timedOut.add(entry.getKey());
            }
        }

        for (String serverName : timedOut) {
            plugin.getLogger().warning("⚠ Backend-Server timeout: " + serverName);
            unregisterServer(serverName);
        }
    }

    /**
     * Check if a server is registered
     */
    public boolean isServerRegistered(String serverName) {
        return registeredServers.containsKey(serverName);
    }

    /**
     * Get all registered server names
     */
    public Set<String> getRegisteredServers() {
        return new HashSet<>(registeredServers.keySet());
    }

    /**
     * Get ServerInfo objects for all registered servers
     */
    public List<ServerInfo> getRegisteredServerInfos() {
        List<ServerInfo> servers = new ArrayList<>();

        for (String serverName : registeredServers.keySet()) {
            ServerInfo info = plugin.getProxy().getServerInfo(serverName);
            if (info != null) {
                servers.add(info);
            }
        }

        return servers;
    }

    /**
     * Check if monitoring is enabled for a specific server
     */
    public boolean isServerMonitored(String serverName) {
        List<String> monitored = plugin.getConfiguration().getStringList("monitored-servers");

        // Empty list = monitor all servers
        if (monitored.isEmpty()) {
            return true;
        }

        return monitored.contains(serverName);
    }

    /**
     * Clear all registered servers
     */
    public void clearAll() {
        registeredServers.clear();
        lastHeartbeat.clear();
        serverNameToId.clear();
    }

    /**
     * Resolve backend server_ids for given Bungee server names, if known
     * via plugin messages from the backend.
     */
    public java.util.List<String> resolveServerIds(java.util.Collection<String> names) {
        java.util.List<String> ids = new java.util.ArrayList<>();
        if (names == null) return ids;
        for (String n : names) {
            String id = serverNameToId.get(n);
            if (id != null && !id.isEmpty()) ids.add(id);
        }
        return ids;
    }
}
