package de.delinkedde.redstoneItemClearBungee;

import de.delinkedde.redstoneItemClearBungee.command.WebPanelCommand;
import de.delinkedde.redstoneItemClearBungee.listener.PluginMessageListener;
import de.delinkedde.redstoneItemClearBungee.manager.ServerManager;
import de.delinkedde.redstoneItemClearBungee.webpanel.WebPanelManager;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.logging.Level;

/**
 * Redstone ItemClear BungeeCord Plugin
 *
 * Ermöglicht Multi-Server WebPanel Support:
 * - Zentrale Authentifizierung
 * - Automatische Server-Erkennung
 * - Permission-Aggregation über alle Backend-Server
 *
 * @author delinked.de
 * @version 1.0
 */
public class RedstoneItemClearBungee extends Plugin {

    private Configuration config;
    private ServerManager serverManager;
    private WebPanelManager webPanelManager;

    @Override
    public void onEnable() {
        getLogger().info("╔═══════════════════════════════════════╗");
        getLogger().info("║  Redstone ItemClear BungeeCord        ║");
        getLogger().info("║  Multi-Server WebPanel Support        ║");
        getLogger().info("╚═══════════════════════════════════════╝");

        // Check online mode
        if (!checkOnlineMode()) {
            getLogger().severe("═══════════════════════════════════════════");
            getLogger().severe("  FEHLER: Unsichere Konfiguration!         ");
            getLogger().severe("═══════════════════════════════════════════");
            getLogger().severe("BungeeCord online_mode ist FALSE!");
            getLogger().severe("");
            getLogger().severe("Das MUSS so sein:");
            getLogger().severe("  online_mode: true in config.yml");
            getLogger().severe("");
            getLogger().severe("Sonst können Spieler UUIDs faken!");
            getLogger().severe("Plugin wird DEAKTIVIERT!");
            getLogger().severe("═══════════════════════════════════════════");
            return;
        }

        try {
            // Load config
            loadConfig();

            // Initialize components
            serverManager = new ServerManager(this);
            webPanelManager = new WebPanelManager(this, serverManager);

            // Register plugin messaging channel
            getProxy().registerChannel("redstone:register");
            getProxy().registerChannel("redstone:unregister");
            getProxy().registerChannel("redstone:heartbeat");

            // Register listeners
            getProxy().getPluginManager().registerListener(this, new PluginMessageListener(this, serverManager));

            // Register command
            getProxy().getPluginManager().registerCommand(this, new WebPanelCommand(this, webPanelManager));

            // Initialize WebPanel
            webPanelManager.initialize();

            getLogger().info("✓ Plugin erfolgreich aktiviert!");
            getLogger().info("✓ Registrierte Backend-Server: " + serverManager.getRegisteredServers().size());

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Fehler beim Aktivieren des Plugins", e);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("Redstone ItemClear BungeeCord wird deaktiviert...");

        if (serverManager != null) {
            serverManager.clearAll();
        }

        getLogger().info("✓ Plugin erfolgreich deaktiviert!");
    }

    /**
     * Check if BungeeCord is in online mode
     */
    private boolean checkOnlineMode() {
        try {
            // Access BungeeCord config
            Configuration bungeeConfig = ConfigurationProvider.getProvider(YamlConfiguration.class)
                .load(new File(getDataFolder().getParentFile().getParentFile(), "config.yml"));

            return bungeeConfig.getBoolean("online_mode", true);
        } catch (Exception e) {
            getLogger().warning("Could not check online_mode - assuming true");
            return true;
        }
    }

    /**
     * Load plugin configuration
     */
    private void loadConfig() throws IOException {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdir();
        }

        File configFile = new File(getDataFolder(), "config.yml");

        if (!configFile.exists()) {
            try (InputStream in = getResourceAsStream("config.yml")) {
                Files.copy(in, configFile.toPath());
            }
        }

        config = ConfigurationProvider.getProvider(YamlConfiguration.class).load(configFile);
    }

    /**
     * Save configuration
     */
    public void saveConfig() {
        try {
            ConfigurationProvider.getProvider(YamlConfiguration.class).save(config, new File(getDataFolder(), "config.yml"));
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save config", e);
        }
    }

    /**
     * Reload configuration
     */
    public void reloadConfig() {
        try {
            loadConfig();
            webPanelManager.reload();
            getLogger().info("Config reloaded successfully");
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not reload config", e);
        }
    }

    public Configuration getConfiguration() {
        return config;
    }

    public ServerManager getServerManager() {
        return serverManager;
    }

    public WebPanelManager getWebPanelManager() {
        return webPanelManager;
    }
}
