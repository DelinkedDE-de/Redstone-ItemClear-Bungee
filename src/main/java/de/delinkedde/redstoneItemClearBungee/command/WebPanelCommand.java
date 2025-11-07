package de.delinkedde.redstoneItemClearBungee.command;

import de.delinkedde.redstoneItemClearBungee.RedstoneItemClearBungee;
import de.delinkedde.redstoneItemClearBungee.webpanel.WebPanelManager;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * BungeeCord WebPanel Command
 * Allows players to verify for all backend servers at once
 */
public class WebPanelCommand extends Command implements TabExecutor {

    private final RedstoneItemClearBungee plugin;
    private final WebPanelManager webPanelManager;

    public WebPanelCommand(RedstoneItemClearBungee plugin, WebPanelManager webPanelManager) {
        super("ricbungee", null, "bungeewebpanel", "bpanel");
        this.plugin = plugin;
        this.webPanelManager = webPanelManager;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) sender;

        if (args.length == 0) {
            sendHelp(player);
            return;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "verify":
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "✖ Usage: /ricbungee verify <code>");
                    return;
                }
                if (!player.hasPermission("redstoneitemclear.webpanel")) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to access the web panel.");
                    player.sendMessage(ChatColor.GRAY + "Required: redstoneitemclear.webpanel");
                    return;
                }
                handleVerify(player, args[1].toUpperCase());
                break;

            case "list":
                handleList(player);
                break;

            case "info":
                handleInfo(player);
                break;

            case "reload":
                if (!player.hasPermission("redstoneitemclear.admin")) {
                    player.sendMessage(ChatColor.RED + "✖ You don't have permission!");
                    return;
                }
                handleReload(player);
                break;

            case "help":
                sendHelp(player);
                break;

            default:
                player.sendMessage(ChatColor.RED + "✖ Unknown sub-command: " + subCommand);
                sendHelp(player);
                break;
        }
    }

    private void handleVerify(ProxiedPlayer player, String code) {
        player.sendMessage(ChatColor.YELLOW + "⏳ Verifying code and checking permissions...");

        webPanelManager.verifyCodeForPlayer(code, player, (success, allowedServers, error) -> {
            plugin.getProxy().getScheduler().runAsync(plugin, () -> {
                if (success) {
                    player.sendMessage("");
                    player.sendMessage(ChatColor.GREEN + "✔ " + ChatColor.BOLD + "Verification successful!");
                    player.sendMessage(ChatColor.GRAY + "You now have access to " + ChatColor.WHITE + allowedServers.size() + ChatColor.GRAY + " server(s):");

                    for (String serverName : allowedServers) {
                        player.sendMessage(ChatColor.GRAY + "  • " + ChatColor.AQUA + serverName);
                    }

                    player.sendMessage("");
                    player.sendMessage(ChatColor.YELLOW + "For security reasons you must verify each server individually.");
                    player.sendMessage(ChatColor.YELLOW + "This code remains valid for 10 minutes. Switch servers and run: " + ChatColor.AQUA + "/ricbungee verify " + code);
                    player.sendMessage("");
                    player.sendMessage(ChatColor.GRAY + "Web Panel: " + ChatColor.AQUA + "" + ChatColor.UNDERLINE + "https://delinkedde.de/minecraft-dashboard.html");
                    player.sendMessage("");
                } else {
                    player.sendMessage("");
                    player.sendMessage(ChatColor.RED + "✖ " + ChatColor.BOLD + "Verification failed!");
                    player.sendMessage(ChatColor.GRAY + (error != null ? error : "The code is invalid or expired."));
                    player.sendMessage(ChatColor.GRAY + "Please generate a new code on the website.");
                    player.sendMessage("");
                }
            });
        });
    }

    private void handleList(ProxiedPlayer player) {
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "⛏ Registered Backend Servers");
        player.sendMessage("");

        var registeredServers = plugin.getServerManager().getRegisteredServers();

        if (registeredServers.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No backend servers with the plugin found.");
        } else {
            for (String serverName : registeredServers) {
                boolean online = plugin.getProxy().getServerInfo(serverName) != null;
                String status = online ? ChatColor.GREEN + "●" : ChatColor.RED + "●";
                player.sendMessage(status + " " + ChatColor.WHITE + serverName);
            }
        }

        player.sendMessage("");
        player.sendMessage(ChatColor.GRAY + "Total: " + ChatColor.WHITE + registeredServers.size() + ChatColor.GRAY + " server(s)");
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleInfo(ProxiedPlayer player) {
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "⛏ Redstone ItemClear " + ChatColor.GRAY + "- Web Panel (BungeeCord)");
        player.sendMessage("");
        player.sendMessage(ChatColor.GRAY + "Username: " + ChatColor.WHITE + player.getName());
        player.sendMessage(ChatColor.GRAY + "UUID: " + ChatColor.WHITE + player.getUniqueId().toString());
        player.sendMessage(ChatColor.GRAY + "Current Server: " + ChatColor.WHITE + (player.getServer() != null ? player.getServer().getInfo().getName() : "None"));
        player.sendMessage("");
        player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "How to login:");
        player.sendMessage(ChatColor.GRAY + "1. Visit " + ChatColor.AQUA + "" + ChatColor.UNDERLINE + "https://delinkedde.de/minecraft-login.html");
        player.sendMessage(ChatColor.GRAY + "2. Enter your username: " + ChatColor.YELLOW + player.getName());
        player.sendMessage(ChatColor.GRAY + "3. You'll receive a 6-digit code");
        player.sendMessage(ChatColor.GRAY + "4. Run: " + ChatColor.YELLOW + "/ricbungee verify <code>");
        player.sendMessage("");
        player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Advantage:");
        player.sendMessage(ChatColor.GRAY + "✓ One verification for " + ChatColor.WHITE + "ALL" + ChatColor.GRAY + " backend servers!");
        player.sendMessage(ChatColor.GRAY + "✓ Automatic permission detection");
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleReload(ProxiedPlayer player) {
        plugin.reloadConfig();
        player.sendMessage(ChatColor.GREEN + "✓ Configuration reloaded!");
    }

    private void sendHelp(ProxiedPlayer player) {
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "⛏ Redstone ItemClear " + ChatColor.GRAY + "- BungeeCord Commands");
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + "/ricbungee verify <code> " + ChatColor.GRAY + "- Verify for all servers");
        player.sendMessage(ChatColor.YELLOW + "/ricbungee list " + ChatColor.GRAY + "- Show registered servers");
        player.sendMessage(ChatColor.YELLOW + "/ricbungee info " + ChatColor.GRAY + "- Show information");
        player.sendMessage(ChatColor.YELLOW + "/ricbungee help " + ChatColor.GRAY + "- Show this help");
        if (player.hasPermission("redstoneitemclear.admin")) {
            player.sendMessage(ChatColor.YELLOW + "/ricbungee reload " + ChatColor.GRAY + "- Reload config");
        }
        player.sendMessage("");
        player.sendMessage(ChatColor.GRAY + "Web Panel: " + ChatColor.AQUA + "" + ChatColor.UNDERLINE + "https://delinkedde.de/minecraft-login.html");
        player.sendMessage(ChatColor.GRAY + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("verify");
            completions.add("list");
            completions.add("info");
            completions.add("help");

            if (sender.hasPermission("redstoneitemclear.admin")) {
                completions.add("reload");
            }
        }

        // Filter based on input
        String input = args[args.length - 1].toLowerCase();
        completions.removeIf(s -> !s.toLowerCase().startsWith(input));

        return completions;
    }
}
