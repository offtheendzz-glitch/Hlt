package site.endmc.cosmetics.command;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import site.endmc.cosmetics.KillCosmeticsPlugin;

public final class CosmeticsCommand implements CommandExecutor, TabCompleter {
    private final KillCosmeticsPlugin plugin;
    public CosmeticsCommand(KillCosmeticsPlugin plugin){this.plugin=plugin;}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(args.length==0||args[0].equalsIgnoreCase("open")){if(sender instanceof Player p)plugin.gui().open(p,0);else sender.sendMessage("Players only.");return true;}
        switch(args[0].toLowerCase()){
            case "toggle" -> {if(sender instanceof Player p){boolean next=!plugin.data().enabled(p.getUniqueId());plugin.data().enabled(p.getUniqueId(),next);p.sendMessage(MiniMessage.miniMessage().deserialize(next?"<green>Đã bật cosmetic.</green>":"<yellow>Đã tắt cosmetic.</yellow>"));}else sender.sendMessage("Players only.");}
            case "unequip" -> {if(sender instanceof Player p){plugin.data().equip(p.getUniqueId(),"");p.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Đã tháo hiệu ứng.</yellow>"));}else sender.sendMessage("Players only.");}
            case "reload" -> {if(!sender.hasPermission("endmccosmetics.admin")){sender.sendMessage("No permission.");return true;}plugin.reloadCosmetics();sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Đã reload ENDMC Cosmetics.</green>"));}
            default -> sender.sendMessage("/cos [open|toggle|unequip|reload]");
        }return true;
    }
    @Override public java.util.List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){return args.length==1?java.util.List.of("open","toggle","unequip","reload"):java.util.List.of();}
}
