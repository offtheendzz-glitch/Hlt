package site.hynel.hlt;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class HLTInventoryListener implements Listener {
    private final HLTPlugin plugin;
    public HLTInventoryListener(HLTPlugin plugin) { this.plugin = plugin; }
    @EventHandler public void onClick(InventoryClickEvent event) { plugin.menu().click(event); }
}
