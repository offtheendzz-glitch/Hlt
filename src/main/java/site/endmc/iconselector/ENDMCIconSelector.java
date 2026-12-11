package site.endmc.iconselector;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class ENDMCIconSelector extends JavaPlugin implements Listener {
    private final Map<String, Icon> icons = new LinkedHashMap<>();
    private final Map<UUID, String> selections = new HashMap<>();
    private File dataFile;
    private YamlConfiguration data;
    private NamespacedKey selectionKey;

    enum Icon {
        SWORD(Material.NETHERITE_SWORD, "SWORD"),
        MACE(Material.MACE, "MACE"),
        CRYSTAL(Material.END_CRYSTAL, "CRYSTAL"),
        SHIELD(Material.SHIELD, "SHIELD"),
        BOW(Material.BOW, "BOW"),
        TRIDENT(Material.TRIDENT, "TRIDENT"),
        AXE(Material.NETHERITE_AXE, "AXE"),
        TOTEM(Material.TOTEM_OF_UNDYING, "TOTEM"),
        PEARL(Material.ENDER_PEARL, "PEARL");

        final Material material;
        final String label;
        Icon(Material material, String label) {
            this.material = material;
            this.label = label;
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        selectionKey = new NamespacedKey(this, "selected_icon");
        dataFile = new File(getDataFolder(), "players.yml");
        loadSelections();
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("icon")).setExecutor(this);
        Objects.requireNonNull(getCommand("icon")).setTabCompleter(this);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new IconExpansion(this).register();
            getLogger().info("PlaceholderAPI expansion registered.");
        }
        getLogger().info("ENDMC Icon Selector enabled.");
    }

    @Override
    public void onDisable() {
        saveSelections();
    }

    private void loadSelections() {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        data = YamlConfiguration.loadConfiguration(dataFile);
        if (data.getConfigurationSection("players") == null) return;
        for (String key : data.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String value = data.getString("players." + key, "NONE").toUpperCase(Locale.ROOT);
                if (value.equals("NONE") || isIcon(value)) selections.put(uuid, value);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private void saveSelections() {
        if (data == null) return;
        data.set("players", null);
        for (Map.Entry<UUID, String> entry : selections.entrySet()) {
            data.set("players." + entry.getKey(), entry.getValue());
        }
        try {
            data.save(dataFile);
        } catch (IOException ex) {
            getLogger().severe("Could not save players.yml: " + ex.getMessage());
        }
    }

    private boolean isIcon(String name) {
        try { Icon.valueOf(name); return true; }
        catch (IllegalArgumentException ex) { return false; }
    }

    public String getSelectedIcon(OfflinePlayer player) {
        if (player == null) return "NONE";
        return selections.getOrDefault(player.getUniqueId(), "NONE");
    }

    private void setIcon(UUID uuid, String icon) {
        selections.put(uuid, icon);
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            if ("NONE".equals(icon)) online.getPersistentDataContainer().remove(selectionKey);
            else online.getPersistentDataContainer().set(selectionKey, PersistentDataType.STRING, icon);
        }
        saveSelections();
    }

    private void openMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "🌙 ENDMC ICON SELECTOR");
        int slot = 10;
        for (Icon icon : Icon.values()) {
            ItemStack item = new ItemStack(icon.material);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + icon.label);
            meta.setLore(List.of(
                ChatColor.GRAY + "Chọn icon này cho tên của bạn",
                ChatColor.DARK_GRAY + "Vật phẩm Minecraft nguyên bản"
            ));
            item.setItemMeta(meta);
            inv.setItem(slot++, item);
        }
        ItemStack none = new ItemStack(Material.BARRIER);
        ItemMeta noneMeta = none.getItemMeta();
        noneMeta.setDisplayName(ChatColor.RED + "NONE");
        noneMeta.setLore(List.of(ChatColor.GRAY + "Không dùng icon"));
        none.setItemMeta(noneMeta);
        inv.setItem(22, none);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!ChatColor.stripColor(event.getView().getTitle()).contains("ENDMC ICON SELECTOR")) return;
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;
        if (clicked.getType() == Material.BARRIER) {
            setIcon(player.getUniqueId(), "NONE");
            player.sendMessage(ChatColor.GREEN + "Đã tắt icon.");
            player.closeInventory();
            return;
        }
        for (Icon icon : Icon.values()) {
            if (clicked.getType() == icon.material) {
                setIcon(player.getUniqueId(), icon.name());
                player.sendMessage(ChatColor.GREEN + "Đã chọn icon " + ChatColor.LIGHT_PURPLE + icon.label);
                player.closeInventory();
                return;
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can open the icon menu.");
                return true;
            }
            if (!player.hasPermission("endmcicon.use")) {
                player.sendMessage(ChatColor.RED + "Bạn không có quyền dùng lệnh này.");
                return true;
            }
            openMenu(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("endmcicon.admin")) return noPermission(sender);
            reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "ENDMC Icon Selector đã reload.");
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length >= 3) {
            if (!sender.hasPermission("endmcicon.admin")) return noPermission(sender);
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Người chơi phải đang online.");
                return true;
            }
            String value = args[2].toUpperCase(Locale.ROOT);
            if (!value.equals("NONE") && !isIcon(value)) {
                sender.sendMessage(ChatColor.RED + "Icon không hợp lệ.");
                return true;
            }
            setIcon(target.getUniqueId(), value);
            sender.sendMessage(ChatColor.GREEN + "Đã đặt icon " + value + " cho " + target.getName());
            return true;
        }

        if (args[0].equalsIgnoreCase("none") || args[0].equalsIgnoreCase("reset")) {
            if (!(sender instanceof Player player)) return true;
            setIcon(player.getUniqueId(), "NONE");
            player.sendMessage(ChatColor.GREEN + "Đã tắt icon.");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "/icon");
        sender.sendMessage(ChatColor.YELLOW + "/icon none");
        sender.sendMessage(ChatColor.YELLOW + "/icon set <player> <sword|mace|crystal|shield|bow|trident|axe|totem|pearl|none>");
        sender.sendMessage(ChatColor.YELLOW + "/icon reload");
        return true;
    }

    private boolean noPermission(CommandSender sender) {
        sender.sendMessage(ChatColor.RED + "Bạn không có quyền.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("none", "reset", "set", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            List<String> names = new ArrayList<>(List.of("sword", "mace", "crystal", "shield", "bow", "trident", "axe", "totem", "pearl", "none"));
            return names;
        }
        return Collections.emptyList();
    }
}
