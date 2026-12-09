package site.hynel.hlt;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class HLTPlugin extends JavaPlugin {
    private HLTStorage storage;
    private HLTMenu menu;
    private HLTNametagManager nametagManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        applyConfigDefaults();
        storage = new HLTStorage(this);
        menu = new HLTMenu(this);
        nametagManager = new HLTNametagManager(this);
        getServer().getPluginManager().registerEvents(new HLTListener(this), this);
        getServer().getPluginManager().registerEvents(new HLTInventoryListener(this), this);
        getServer().getPluginManager().registerEvents(nametagManager, this);
        nametagManager.start();
        getCommand("hlt").setExecutor(this::onHltCommand);
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new HLTPlaceholders(this).register();
            getLogger().info("PlaceholderAPI hooked.");
        }
        getLogger().info("HLT enabled. Loaded " + storage.size() + " player records.");
    }

    @Override
    public void onDisable() {
        if (nametagManager != null) nametagManager.stop();
        if (storage != null) storage.saveAll();
    }

    private boolean onHltCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("hlt.admin")) {
                sender.sendMessage(color(getConfig().getString("messages.no-permission")));
                return true;
            }
            reloadConfig();
            if (nametagManager != null) nametagManager.refreshAll();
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

    private void applyConfigDefaults() {
        org.bukkit.configuration.file.YamlConfiguration defaults = new org.bukkit.configuration.file.YamlConfiguration();
        try (java.io.InputStream input = getResource("config.yml")) {
            if (input != null) defaults.load(new java.io.InputStreamReader(input, java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception exception) {
            getLogger().warning("Could not load bundled config defaults: " + exception.getMessage());
        }
        // Migrate older named / 10-tier configs to the 5-tier ENDMC rank scale.
        var currentTiers = getConfig().getConfigurationSection("hlt-tiers");
        boolean migrateTiers = currentTiers == null
            || currentTiers.getKeys(false).stream().anyMatch(key -> !key.matches("[1-5]"))
            || !currentTiers.getKeys(false).containsAll(java.util.Set.of("1", "2", "3", "4", "5"));
        if (migrateTiers) {
            getConfig().set("hlt-tiers", null);
            var defaultTiers = defaults.getConfigurationSection("hlt-tiers");
            if (defaultTiers != null) {
                for (String key : defaultTiers.getKeys(false)) {
                    getConfig().set("hlt-tiers." + key, defaultTiers.getConfigurationSection(key).getValues(false));
                }
            }
        }
        getConfig().addDefaults(defaults);
        getConfig().options().copyDefaults(true);
        saveConfig();
    }

    public HLTStorage data() { return storage; }
    public HLTMenu menu() { return menu; }
    public HLTNametagManager nametagManager() { return nametagManager; }

    /** HLT 5 is the entry tier; HLT 1 is the highest tier. */
    public int tierLevel(int rating) {
        int selected = 5;
        if (getConfig().getConfigurationSection("hlt-tiers") == null) return selected;
        for (String key : getConfig().getConfigurationSection("hlt-tiers").getKeys(false)) {
            try {
                int level = Integer.parseInt(key);
                if (level >= 1 && level <= 5
                    && rating >= getConfig().getInt("hlt-tiers." + key + ".min-rating")
                    && level < selected) {
                    selected = level;
                }
            } catch (NumberFormatException ignored) { }
        }
        return selected;
    }

    public String tierName(int rating) { return String.valueOf(tierLevel(rating)); }

    public String tierColor(int rating) {
        String path = "hlt-tiers." + tierLevel(rating) + ".color";
        return hex(getConfig().getString(path, "#AAAAAA"));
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
