package site.hynel.hlt;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class HLTInventoryListener implements Listener {
    private final HLTPlugin plugin;
    public HLTInventoryListener(HLTPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        plugin.menu().click(event);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        plugin.menu().onClose(event);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !plugin.menu().isViewing(player)) return;
        // Block any drag touching the HLT menu; drags wholly inside player inventory are allowed.
        int topSize = event.getView().getTopInventory().getSize();
        if (event.getRawSlots().stream().anyMatch(slot -> slot < topSize)) {
            event.setCancelled(true);
        }
    }
}
