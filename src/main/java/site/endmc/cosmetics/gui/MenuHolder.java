package site.endmc.cosmetics.gui;
import org.bukkit.inventory.*;
public final class MenuHolder implements InventoryHolder {
    public final String type, effectId; public final int page; private Inventory inventory;
    public MenuHolder(String type,int page,String effectId){this.type=type;this.page=page;this.effectId=effectId;}
    public void inventory(Inventory inv){inventory=inv;}
    @Override public Inventory getInventory(){return inventory;}
}
