package de.delinkedde.redstoneItemClearBungee.webpanel;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import de.delinkedde.redstoneItemClearBungee.RedstoneItemClearBungee;
import de.delinkedde.redstoneItemClearBungee.manager.ServerManager;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Manages WebPanel authentication and API communication for BungeeCord
 */
public class WebPanelManager {

    private final RedstoneItemClearBungee plugin;
    private final ServerManager serverManager;
    private final Gson gson = new Gson();
    private String apiUrl;
    private String apiKey;
    private boolean initialized = false;

    public WebPanelManager(RedstoneItemClearBungee plugin, ServerManager serverManager) {
        this.plugin = plugin;
        this.serverManager = serverManager;
    }

    /**
     * Initialize WebPanel features
     */
    public void initialize() {
        this.apiUrl = plugin.getConfiguration().getString("webpanel.api-url", "https://delinkedde.de/api/minecraft");
        this.apiKey = plugin.getConfiguration().getString("webpanel.api-key", "");

        if (apiKey.isEmpty()) {
            plugin.getLogger().info("No API key found - will register on first verification request");
        } else {
            initialized = true;
            plugin.getLogger().info("✓ WebPanel initialized with existing API key");
        }

        // Start periodic user access sync
        plugin.getProxy().getScheduler().schedule(plugin, this::syncUserAccess, 5, 5, TimeUnit.MINUTES);
    }

    /**
     * Reload configuration
     */
    public void reload() {
        this.apiUrl = plugin.getConfiguration().getString("webpanel.api-url", "https://delinkedde.de/api/minecraft");
        this.apiKey = plugin.getConfiguration().getString("webpanel.api-key", "");
    }

    /**
     * Verify a code and get all servers the player has access to
     */
    public void verifyCodeForPlayer(String code, ProxiedPlayer player, VerificationCallback callback) {
        plugin.getProxy().getScheduler().runAsync(plugin, () -> {
            try {
                // Get player's current server name
                List<String> allowedServers = new ArrayList<>();
                try {
                    String current = player.getServer() != null ? player.getServer().getInfo().getName() : null;
                    if (current != null && !current.isEmpty()) {
                        allowedServers.add(current);
                        plugin.getLogger().info("Player " + player.getName() + " is on server: " + current);
                    }
                } catch (Exception e) {
                    plugin.getLogger().warning("Could not get player's current server: " + e.getMessage());
                }

                // Ensure we have an API key
                if (!initialized || apiKey.isEmpty()) {
                    if (!registerWithApi()) {
                        callback.onResult(false, Collections.emptyList(), "Failed to register with API");
                        return;
                    }
                }

                // Verify the code - this creates the session
                JsonObject payload = new JsonObject();
                payload.addProperty("code", code);
                payload.addProperty("uuid", player.getUniqueId().toString());
                payload.addProperty("username", player.getName());

                JsonObject response = sendPostRequest(apiUrl + "/auth/verify", payload, apiKey);

                if (response != null && response.has("success") && response.get("success").getAsBoolean()) {
                    // Success! Now grant access to backend servers (NOT the proxy)
                    if (!allowedServers.isEmpty()) {
                        plugin.getLogger().info("Granting access to backend servers: " + allowedServers);
                        updateUserAccessBulk(player.getUniqueId().toString(), player.getName(), allowedServers);
                    } else {
                        plugin.getLogger().warning("No backend servers found to grant access to!");
                    }

                    callback.onResult(true, allowedServers, null);
                } else {
                    callback.onResult(false, Collections.emptyList(), "Invalid or expired code");
                }

            } catch (Exception e) {
                plugin.getLogger().warning("Verification failed: " + e.getMessage());
                e.printStackTrace();
                callback.onResult(false, Collections.emptyList(), e.getMessage());
            }
        });
    }

    /**
     * Register BungeeCord proxy with API
     */
    private boolean registerWithApi() {
        try {
            JsonObject payload = new JsonObject();
            payload.addProperty("serverId", "bungeecord_proxy");
            payload.addProperty("hostname", "BungeeCord Proxy");
            payload.addProperty("displayName", "Network");
            payload.addProperty("version", "BungeeCord");
            payload.addProperty("isBungeecord", true);
            payload.addProperty("onlineMode", true);

            JsonObject response = sendPostRequest(apiUrl + "/servers/register", payload, null);

            if (response != null && response.has("apiKey")) {
                this.apiKey = response.get("apiKey").getAsString();

                // Save to config
                plugin.getConfiguration().set("webpanel.api-key", apiKey);
                plugin.saveConfig();

                initialized = true;
                plugin.getLogger().info("✓ BungeeCord registered with API successfully");
                return true;
            }

            return false;
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to register with API: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update user access for multiple servers at once
     */
    private void updateUserAccessBulk(String uuid, String username, List<String> serverNames) {
        try {
            if (!initialized) return;

            JsonArray usersArray = new JsonArray();
            JsonObject userObj = new JsonObject();
            userObj.addProperty("uuid", uuid);
            userObj.addProperty("username", username);
            usersArray.add(userObj);

            JsonArray serverNamesArray = new JsonArray();
            for (String name : serverNames) {
                serverNamesArray.add(name);
            }

            // If we know backend server_ids for these names, include them for exact matching
            java.util.List<String> serverIds = serverManager.resolveServerIds(serverNames);
            JsonArray serverIdsArray = new JsonArray();
            for (String id : serverIds) {
                serverIdsArray.add(id);
            }

            JsonObject payload = new JsonObject();
            payload.add("users", usersArray);
            payload.add("serverNames", serverNamesArray);
            if (!serverIds.isEmpty()) {
                payload.add("serverIds", serverIdsArray);
            }

            // Call the dedicated Bungee endpoint, requires Bungee API key
            sendPostRequest(apiUrl + "/users/bulk-access-servers", payload, apiKey);

        } catch (Exception e) {
            plugin.getLogger().warning("Failed to update bulk user access: " + e.getMessage());
        }
    }

    /**
     * Sync all online players' permissions to API
     */
    private void syncUserAccess() {
        if (!initialized) return;

        try {
            for (ProxiedPlayer player : plugin.getProxy().getPlayers()) {
                // Check which servers the player has permission for
                List<String> allowedServers = new ArrayList<>();

                for (String serverName : serverManager.getRegisteredServers()) {
                    // For now, add all registered servers
                    // In a real implementation, you'd check permissions via plugin messaging
                    allowedServers.add(serverName);
                }

                if (!allowedServers.isEmpty()) {
                    updateUserAccessBulk(player.getUniqueId().toString(), player.getName(), allowedServers);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to sync user access: " + e.getMessage());
        }
    }

    /**
     * Send POST request to API
     */
    private JsonObject sendPostRequest(String endpoint, JsonObject payload, String apiKeyHeader) throws IOException {
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("User-Agent", "RedstoneItemClear-BungeeCord/1.0");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);

        if (apiKeyHeader != null && !apiKeyHeader.isEmpty()) {
            conn.setRequestProperty("X-API-Key", apiKeyHeader);
        }

        conn.setDoOutput(true);

        // Send payload
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = gson.toJson(payload).getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // Read response
        int responseCode = conn.getResponseCode();
        if (responseCode >= 200 && responseCode < 300) {
            try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8)) {
                String response = scanner.useDelimiter("\\A").next();
                return gson.fromJson(response, JsonObject.class);
            }
        } else {
            plugin.getLogger().warning("API request failed with code: " + responseCode);
            return null;
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Callback interface for verification results
     */
    public interface VerificationCallback {
        void onResult(boolean success, List<String> allowedServers, String error);
    }
}
