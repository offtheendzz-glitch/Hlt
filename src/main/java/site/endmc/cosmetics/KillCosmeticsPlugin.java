package site.endmc.cosmetics;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import site.endmc.cosmetics.command.CosmeticsCommand;
import site.endmc.cosmetics.effect.*;
import site.endmc.cosmetics.gui.CosmeticsGui;
import site.endmc.cosmetics.listener.CosmeticsListener;
import site.endmc.cosmetics.storage.PlayerData;
import site.endmc.cosmetics.token.TokenBridge;

public final class KillCosmeticsPlugin extends JavaPlugin {
    private EffectRegistry effects; private EffectEngine engine; private PlayerData data; private TokenBridge token; private CosmeticsGui gui;
    @Override public void onEnable(){
        saveDefaultConfig();saveResource("messages.yml",false);saveResource("effects.yml",false);
        data=new PlayerData(this);token=new TokenBridge(this);reloadCosmetics();
        CosmeticsCommand command=new CosmeticsCommand(this);getCommand("cos").setExecutor(command);getCommand("cos").setTabCompleter(command);
        getServer().getPluginManager().registerEvents(new CosmeticsListener(this),this);
        getLogger().info("ENDMC Kill Cosmetics enabled. Effects: "+effects.all().size());
    }
    public void reloadCosmetics(){reloadConfig();if(effects==null)effects=new EffectRegistry();effects.load(this);if(engine==null)engine=new EffectEngine(this);gui=new CosmeticsGui(this,effects,data);}
    public void buyOrEquip(Player player,CosmeticEffect effect,int page){
        try{
            if(data.owns(player.getUniqueId(),effect.id())){data.equip(player.getUniqueId(),effect.id());player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Đã trang bị <white>"+effect.name()+"</white>.</green>"));gui.open(player,page);return;}
            if(!token.available()){player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Không tìm thấy ENDMC-Token-Premium hoặc API Token không khả dụng.</red>"));return;}
            double balance=token.balance(player);if(balance+1.0e-8<effect.price()){player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Bạn không đủ Token. Cần "+effect.price()+" Token.</red>"));return;}
            token.setBalance(player,balance-effect.price());data.addOwned(player.getUniqueId(),effect.id());data.equip(player.getUniqueId(),effect.id());
            player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Đã mua và trang bị <white>"+effect.name()+"</white> với giá <gold>"+effect.price()+" Token</gold>.</green>"));gui.open(player,page);
        }catch(Exception ex){getLogger().warning("Token purchase failed for "+player.getName()+": "+ex.getMessage());player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Không thể kết nối API Token. Kiểm tra ENDMC-Token-Premium.</red>"));}
    }
    public void preview(Player p,CosmeticEffect e){engine.play(p.getLocation().clone().add(0,.1,0),e);}
    public EffectRegistry effects(){return effects;} public EffectEngine engine(){return engine;} public PlayerData data(){return data;} public CosmeticsGui gui(){return gui;}
}
