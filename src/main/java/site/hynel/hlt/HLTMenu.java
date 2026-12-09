package site.hynel.hlt;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.*;

public final class HLTMenu {
    private final HLTPlugin plugin;
    private final Map<UUID, String> views = new HashMap<>();
    private final Map<UUID, Inventory> openMenus = new HashMap<>();

    public HLTMenu(HLTPlugin plugin) { this.plugin = plugin; }

    public void openMain(Player p) {
        PlayerData d = plugin.data().get(p.getUniqueId());
        Inventory inv = Bukkit.createInventory(null, 54, HLTPlugin.color("&8&lHLT &8» &fPROFILE"));
        fill(inv);
        inv.setItem(4, item(Material.NETHERITE_SWORD, "&6&l" + p.getName(),
            "&7Rating: &e" + d.rating, "&7Tier: " + plugin.tierColor(d.rating) + plugin.tierName(d.rating),
            "&7K/D: &f" + String.format(Locale.US, "%.2f", d.kd()),
            "&7Kills: &a" + d.kills + " &8| &7Deaths: &c" + d.deaths,
            "&7Killstreak: &e" + d.streak + " &8| &7Best: &6" + d.bestStreak));
        inv.setItem(20, item(Material.PLAYER_HEAD, "&b&lPVP STATS", "&7Xem chỉ số chiến đấu của bạn."));
        inv.setItem(22, item(Material.GOLD_INGOT, "&6&lTOP HLT", "&7Bảng xếp hạng rating."));
        inv.setItem(24, item(Material.ANVIL, "&d&lTÙY CHỈNH", "&7Đổi biểu tượng và màu HLT."));
        inv.setItem(49, item(Material.BARRIER, "&cĐóng"));
        p.openInventory(inv);
        views.put(p.getUniqueId(), "main");
        openMenus.put(p.getUniqueId(), inv);
    }

    public void openTop(Player p) {
        Inventory inv = Bukkit.createInventory(null, 54, HLTPlugin.color("&8&lHLT &8» &6TOP"));
        fill(inv);
        int slot = 10, rank = 1;
        for (PlayerData d : plugin.data().top(plugin.getConfig().getInt("settings.leaderboard-size", 10))) {
            inv.setItem(slot, item(Material.PLAYER_HEAD, "&e#" + rank + " &f" + plugin.data().name(d.uuid),
                "&7Rating: &6" + d.rating, "&7Tier: " + plugin.tierColor(d.rating) + plugin.tierName(d.rating),
                "&7Kills: &a" + d.kills + " &8| &7Deaths: &c" + d.deaths));
            slot += slot % 9 == 7 ? 3 : 1; rank++;
        }
        inv.setItem(49, item(Material.ARROW, "&cQuay lại"));
        p.openInventory(inv);
        views.put(p.getUniqueId(), "top");
        openMenus.put(p.getUniqueId(), inv);
    }

    public void openCustomize(Player p, boolean colors) {
        List<String> options = plugin.getConfig().getStringList(colors ? "customization.colors" : "customization.sword-icons");
        Inventory inv = Bukkit.createInventory(null, 54, HLTPlugin.color(colors ? "&8HLT » &bCHỌN MÀU" : "&8HLT » &dCHỌN ICON"));
        fill(inv);
        PlayerData d = plugin.data().get(p.getUniqueId());
        int slot = 10;
        for (String value : options) {
            if (slot >= 44) break;
            String display = colors ? HLTPlugin.hex(value) + "■" : value;
            inv.setItem(slot, item(Material.NAME_TAG, display, "&7Nhấn để chọn", "&8" + value));
            slot += slot % 9 == 7 ? 3 : 1;
        }
        inv.setItem(45, item(Material.ARROW, "&cQuay lại"));
        if (!colors) inv.setItem(49, item(Material.PAINTING, "&bChọn màu tên HLT", "&7Nhấn để mở bảng màu."));
        p.openInventory(inv);
        views.put(p.getUniqueId(), colors ? "colors" : "icons");
        openMenus.put(p.getUniqueId(), inv);
    }

    public void click(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String view = views.get(p.getUniqueId());
        if (view == null || !isViewing(p)) return;
        int slot = e.getRawSlot();
        int topSize = e.getView().getTopInventory().getSize();

        // Keep the HLT menu protected, but do not block normal clicks in the player's inventory.
        // Shift-clicks from the player inventory are blocked so items cannot be transferred into the menu.
        if (slot < 0) return;
        if (slot >= topSize) {
            if (e.isShiftClick() || e.getClick() == org.bukkit.event.inventory.ClickType.DOUBLE_CLICK) e.setCancelled(true);
            return;
        }
        e.setCancelled(true);
        if (view.equals("main")) {
            if (slot == 20) openStats(p);
            else if (slot == 22) openTop(p);
            else if (slot == 24) openCustomize(p, false);
            else if (slot == 49) p.closeInventory();
        } else if (view.equals("stats") || view.equals("top")) {
            if (slot == 49) openMain(p);
        } else if (view.equals("icons") || view.equals("colors")) {
            if (slot == 45) { openMain(p); return; }
            if (view.equals("icons") && slot == 49) { openCustomize(p, true); return; }
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta() || !clicked.getItemMeta().hasLore()) return;
            List<String> lore = clicked.getItemMeta().getLore();
            String raw = lore.get(lore.size() - 1);
            String value = raw.startsWith("§8") ? raw.substring(2) : raw;
            PlayerData d = plugin.data().get(p.getUniqueId());
            if (view.equals("icons") && plugin.getConfig().getBoolean("customization.allow-player-icon", true)) d.icon = value;
            if (view.equals("colors") && plugin.getConfig().getBoolean("customization.allow-player-color", true)) d.color = value;
            plugin.data().save(d);
            p.sendMessage(HLTPlugin.color("&aĐã lưu tùy chỉnh HLT."));
            openMain(p);
        }
    }

    public boolean isViewing(Player player) {
        return player != null && openMenus.get(player.getUniqueId()) == player.getOpenInventory().getTopInventory();
    }

    public void onClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        UUID uuid = player.getUniqueId();
        if (openMenus.get(uuid) == event.getInventory()) {
            openMenus.remove(uuid);
            views.remove(uuid);
        }
    }

    private void openStats(Player p) {
        PlayerData d = plugin.data().get(p.getUniqueId());
        Inventory inv = Bukkit.createInventory(null, 54, HLTPlugin.color("&8HLT » &bPVP STATS"));
        fill(inv);
        inv.setItem(22, item(Material.IRON_SWORD, "&b&lPVP STATISTICS",
            "&7Rating: &e" + d.rating, "&7Tier: " + plugin.tierColor(d.rating) + plugin.tierName(d.rating),
            "&7Kills: &a" + d.kills, "&7Deaths: &c" + d.deaths,
            "&7K/D: &f" + String.format(Locale.US, "%.2f", d.kd()),
            "&7Streak: &e" + d.streak, "&7Best streak: &6" + d.bestStreak));
        inv.setItem(49, item(Material.ARROW, "&cQuay lại"));
        p.openInventory(inv);
        views.put(p.getUniqueId(), "stats");
        openMenus.put(p.getUniqueId(), inv);
    }

    private void fill(Inventory inv) {
        ItemStack pane = item(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < inv.getSize(); i++) if (i < 9 || i >= inv.getSize() - 9 || i % 9 == 0 || i % 9 == 8) inv.setItem(i, pane);
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(HLTPlugin.color(name));
            meta.setLore(Arrays.stream(lore).map(HLTPlugin::color).toList());
            stack.setItemMeta(meta);
        }
        return stack;
    }
}

