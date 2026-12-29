package site.endmc.cosmetics.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.plugin.java.JavaPlugin;
import site.endmc.cosmetics.KillCosmeticsPlugin;
import site.endmc.cosmetics.gui.MenuHolder;

public final class CosmeticsListener implements Listener {
    private final KillCosmeticsPlugin plugin;
    public CosmeticsListener(KillCosmeticsPlugin plugin){this.plugin=plugin;}
    @EventHandler public void onDeath(PlayerDeathEvent event){
        Player victim=event.getEntity(), killer=victim.getKiller(); if(killer==null||killer.equals(victim))return;
        String id=plugin.data().equipped(killer.getUniqueId()); if(id==null||id.isBlank()||!plugin.data().enabled(killer.getUniqueId()))return;
        if(!plugin.data().enabled(victim.getUniqueId()))return;
        var effect=plugin.effects().get(id);if(effect!=null)plugin.engine().play(victim.getLocation().clone().add(0,.15,0),effect);
    }
    @EventHandler public void onClick(InventoryClickEvent event){
        if(!(event.getView().getTopInventory().getHolder(false) instanceof MenuHolder holder))return;
        event.setCancelled(true); if(!(event.getWhoClicked() instanceof Player player))return;
        if(event.getClickedInventory()==null||event.getClickedInventory()!=event.getView().getTopInventory())return;
        plugin.gui().click(player,holder,event.getRawSlot());
    }
    @EventHandler public void onDrag(InventoryDragEvent event){if(event.getView().getTopInventory().getHolder(false) instanceof MenuHolder)event.setCancelled(true);}
}
