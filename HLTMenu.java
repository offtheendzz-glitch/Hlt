package site.hynel.hlt;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public final class HLTMenu {
    private final HLTPlugin plugin;

    public HLTMenu(HLTPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = HLTPlugin.color(plugin.getConfig().getString("settings.menu-title", "&8&lHLT"));
        int size = plugin.getConfig().getInt("settings.menu-size", 54);
        size = Math.max(9, Math.min(54, (size / 9) * 9));
        Inventory inv = Bukkit.createInventory(null, size, title);

        inv.setItem(4, item(Material.NETHERITE_SWORD, "&6&lHLT PROFILE",
                List.of("&7Người chơi: &f" + player.getName(),
                        "&7Rating: &e1000",
                        "&7Tier: &aROOKIE",
                        "",
                        "&8Bản khởi tạo HLT - dữ liệu PvP sẽ được nối vào.")));

        inv.setItem(20, item(Material.PLAYER_HEAD, "&b&lHỒ SƠ PvP",
                List.of("&7Xem Kill, Death, K/D và Kill Streak.")));
        inv.setItem(22, item(Material.GOLD_INGOT, "&6&lTOP HLT",
                List.of("&7Bảng xếp hạng người chơi.")));
        inv.setItem(24, item(Material.ANVIL, "&d&lTÙY CHỈNH",
                List.of("&715 icon kiếm và bảng màu HLT.")));
        player.openInventory(inv);
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(HLTPlugin.color(name));
            meta.setLore(lore.stream().map(HLTPlugin::color).toList());
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
