package site.hynel.hlt;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class HLTPlugin extends JavaPlugin {
    private HLTMenu menu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        menu = new HLTMenu(this);

        getCommand("hlt").setExecutor(this::onHltCommand);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new HLTPlaceholders(this).register();
            getLogger().info("PlaceholderAPI hooked.");
        }
        getLogger().info("Hynel-HLT enabled.");
    }

    private boolean onHltCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("hlt.admin")) {
                sender.sendMessage(color(getConfig().getString("messages.no-permission")));
                return true;
            }
            reloadConfig();
            sender.sendMessage(color(getConfig().getString("messages.reload")));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(color(getConfig().getString("messages.player-only")));
            return true;
        }
        if (!player.hasPermission("hlt.use")) {
            player.sendMessage(color(getConfig().getString("messages.no-permission")));
            return true;
        }
        menu.open(player);
        return true;
    }

    public String getRankColor(String group) {
        String value = getConfig().getString("rank-colors." + group.toLowerCase(), "#FFFFFF");
        return value == null ? "#FFFFFF" : value;
    }

    public static String color(String input) {
        if (input == null) return "";
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String hex(String input) {
        if (input == null) return "§f";
        try {
            return net.md_5.bungee.api.ChatColor.of(input).toString();
        } catch (IllegalArgumentException ex) {
            return "§f";
        }
    }
}
