package site.hynel.hlt;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class HLTPlugin extends JavaPlugin {
    private HLTStorage storage;
    private HLTMenu menu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        storage = new HLTStorage(this);
        menu = new HLTMenu(this);
        getServer().getPluginManager().registerEvents(new HLTListener(this), this);
        getServer().getPluginManager().registerEvents(new HLTInventoryListener(this), this);
        getCommand("hlt").setExecutor(this::onHltCommand);
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new HLTPlaceholders(this).register();
            getLogger().info("PlaceholderAPI hooked.");
        }
        getLogger().info("HLT enabled. Loaded " + storage.size() + " player records.");
    }

    @Override
    public void onDisable() {
        if (storage != null) storage.saveAll();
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
        menu.openMain(player);
        return true;
    }

    public HLTStorage data() { return storage; }
    public HLTMenu menu() { return menu; }

    public String tierName(int rating) {
        String selected = "ROOKIE";
        for (String key : getConfig().getConfigurationSection("hlt-tiers").getKeys(false)) {
            int min = getConfig().getInt("hlt-tiers." + key + ".min-rating");
            if (rating >= min && min >= getConfig().getInt("hlt-tiers." + selected.toLowerCase() + ".min-rating", 0)) {
                selected = ChatColor.stripColor(color(getConfig().getString("hlt-tiers." + key + ".display", key)));
            }
        }
        return selected;
    }

    public String tierColor(int rating) {
        String selected = "rookie";
        for (String key : getConfig().getConfigurationSection("hlt-tiers").getKeys(false)) {
            if (rating >= getConfig().getInt("hlt-tiers." + key + ".min-rating")) selected = key;
        }
        return hex(getConfig().getString("hlt-tiers." + selected + ".color", "#AAAAAA"));
    }

    public String rankColor(String group) {
        return getConfig().getString("rank-colors." + group.toLowerCase(), "#FFFFFF");
    }

    public static String color(String input) {
        return input == null ? "" : ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String hex(String input) {
        if (input == null) return "§f";
        try { return net.md_5.bungee.api.ChatColor.of(input).toString(); }
        catch (IllegalArgumentException ex) { return "§f"; }
    }
}
