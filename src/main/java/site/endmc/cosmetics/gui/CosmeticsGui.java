package site.endmc.cosmetics.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import site.endmc.cosmetics.effect.*;
import site.endmc.cosmetics.storage.PlayerData;
import java.util.*;

public final class CosmeticsGui {
    private final JavaPlugin plugin; private final EffectRegistry registry; private final PlayerData data; private final MiniMessage mm=MiniMessage.miniMessage();
    public CosmeticsGui(JavaPlugin p,EffectRegistry r,PlayerData d){plugin=p;registry=r;data=d;}
    private Component text(String s){return mm.deserialize(s);}
    private ItemStack item(Material material,String name,List<String> lore){ItemStack it=new ItemStack(material);ItemMeta m=it.getItemMeta();m.displayName(text(name));m.lore(lore.stream().map(this::text).toList());it.setItemMeta(m);return it;}
    public void open(Player player,int page){
        MenuHolder h=new MenuHolder("list",page,null); Inventory inv=Bukkit.createInventory(h,54,text(plugin.getConfig().getString("settings.title","<light_purple>ENDMC COSMETICS</light_purple>")));h.inventory(inv);
        List<CosmeticEffect> list=new ArrayList<>(registry.all()); int start=page*45;
        for(int slot=0;slot<45 && start+slot<list.size();slot++){
            CosmeticEffect e=list.get(start+slot); boolean owned=data.owns(player.getUniqueId(),e.id()); boolean equipped=e.id().equals(data.equipped(player.getUniqueId()));
            Material icon;try{icon=Material.valueOf(e.icon());}catch(Exception ex){icon=Material.NETHER_STAR;}
            inv.setItem(slot,item(icon,"<gradient:#8A2BE2:#FF304F><bold>"+e.name()+"</bold></gradient>",List.of("<gray>"+e.description()+"</gray>","<dark_gray>Danh mục: "+e.category()+"</dark_gray>","<gold>Giá: "+e.price()+" Token</gold>",owned?"<green>Đã sở hữu</green>":"<yellow>Nhấn để xem / mua</yellow>",equipped?"<aqua>Đang trang bị</aqua>":"")));
        }
        inv.setItem(45,item(Material.ARROW,"<yellow>Trang trước</yellow>",List.of()));
        inv.setItem(49,item(Material.BARRIER,"<red>Tắt hiệu ứng</red>",List.of("<gray>Tháo hiệu ứng đang trang bị</gray>")));
        inv.setItem(53,item(Material.ARROW,"<yellow>Trang sau</yellow>",List.of())); player.openInventory(inv);
    }
    public void details(Player p,CosmeticEffect e,int page){
        MenuHolder h=new MenuHolder("detail",page,e.id());Inventory inv=Bukkit.createInventory(h,27,text("<gradient:#8A2BE2:#FF304F>"+e.name()+"</gradient>"));h.inventory(inv);
        Material icon;try{icon=Material.valueOf(e.icon());}catch(Exception ex){icon=Material.NETHER_STAR;}
        inv.setItem(13,item(icon,"<white>"+e.name()+"</white>",List.of("<gray>"+e.description()+"</gray>","<gold>"+e.price()+" Token</gold>")));
        inv.setItem(11,item(Material.SPYGLASS,"<aqua>Xem trước</aqua>",List.of()));
        inv.setItem(15,item(data.owns(p.getUniqueId(),e.id())?Material.LIME_DYE:Material.GOLD_INGOT,data.owns(p.getUniqueId(),e.id())?"<green>Trang bị</green>":"<gold>Mua bằng Token</gold>",List.of()));
        inv.setItem(22,item(Material.ARROW,"<yellow>Quay lại</yellow>",List.of()));p.openInventory(inv);
    }
    public void click(Player p,MenuHolder h,int slot){
        if(h.type.equals("list")){
            if(slot==45){open(p,Math.max(0,h.page-1));return;} if(slot==53){open(p,h.page+1);return;}
            if(slot==49){data.equip(p.getUniqueId(),"");p.sendMessage(text("<yellow>Đã tháo hiệu ứng.</yellow>"));open(p,h.page);return;}
            if(slot<0||slot>=45)return; List<CosmeticEffect> list=new ArrayList<>(registry.all());int i=h.page*45+slot;if(i<list.size())details(p,list.get(i),h.page);
        } else if(h.type.equals("detail")){
            CosmeticEffect e=registry.get(h.effectId);if(e==null){open(p,h.page);return;}
            if(slot==22){open(p,h.page);return;}
            if(slot==11){plugin.getServer().getScheduler().runTask(plugin,()->((site.endmc.cosmetics.KillCosmeticsPlugin)plugin).preview(p,e));p.sendMessage(text("<aqua>Đang xem trước hiệu ứng "+e.name()+".</aqua>"));return;}
            if(slot==15)((site.endmc.cosmetics.KillCosmeticsPlugin)plugin).buyOrEquip(p,e,h.page);
        }
    }
}
