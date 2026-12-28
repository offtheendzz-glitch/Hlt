package site.endmc.cosmetics;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;

public final class KillCosmeticsPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Map<UUID,String> equipped = new HashMap<>();
    private final Map<UUID,Set<String>> owned = new HashMap<>();
    private final Set<UUID> disabled = new HashSet<>();
    private final Set<BukkitRunnable> active = new HashSet<>();
    private NamespacedKey effectKey, pageKey;
    private int activeCount;
    private File playerFile;
    private org.bukkit.configuration.file.YamlConfiguration playerData;

    @Override public void onEnable() {
        saveDefaultConfig();
        effectKey = new NamespacedKey(this,"effect");
        pageKey = new NamespacedKey(this,"page");
        loadPlayers();
        Objects.requireNonNull(getCommand("cos")).setExecutor(this);
        getServer().getPluginManager().registerEvents(this,this);
        Plugin token = tokenPlugin();
        if (token == null && getConfig().getBoolean("settings.require-token-plugin",true))
            getLogger().warning("HynelToken not found. Shop purchases are disabled until ENDMC-Token-Premium is installed.");
        getLogger().info("Loaded "+effectIds().size()+" configured cosmetics.");
    }
    @Override public void onDisable() {
        for (BukkitRunnable task : new HashSet<>(active)) task.cancel();
        active.clear(); activeCount=0; savePlayers();
    }
    private Component text(String s){return mm.deserialize(s==null?"":s);}
    private String prefix(){return getConfig().getString("settings.prefix","<gray>ENDMC » </gray>");}
    private void tell(CommandSender s,String msg){s.sendMessage(text(prefix()+msg));}
    private List<String> effectIds(){
        var sec=getConfig().getConfigurationSection("effects");
        if(sec==null)return List.of();
        return sec.getKeys(false).stream().filter(id->getConfig().getBoolean("effects."+id+".enabled",true)).sorted().toList();
    }
    private Plugin tokenPlugin(){
        String name=getConfig().getString("settings.token-plugin-name","ENDMC-Token-Premium");
        Plugin p=Bukkit.getPluginManager().getPlugin(name);
        if(p==null || !p.isEnabled()) return null;
        try { p.getClass().getMethod("getTokenBalance",OfflinePlayer.class); p.getClass().getMethod("setTokenBalance",OfflinePlayer.class,double.class); return p; }
        catch(NoSuchMethodException ex){return null;}
    }
    private double balance(Player p) throws Exception {
        Plugin token=tokenPlugin(); if(token==null)throw new IllegalStateException("Token plugin unavailable");
        Method m=token.getClass().getMethod("getTokenBalance",OfflinePlayer.class);
        return ((Number)m.invoke(token,p)).doubleValue();
    }
    private boolean charge(Player p,double amount) throws Exception {
        Plugin token=tokenPlugin(); if(token==null)throw new IllegalStateException("Token plugin unavailable");
        Method get=token.getClass().getMethod("getTokenBalance",OfflinePlayer.class);
        Method set=token.getClass().getMethod("setTokenBalance",OfflinePlayer.class,double.class);
        double current=((Number)get.invoke(token,p)).doubleValue();
        if(!Double.isFinite(current)||current<amount)return false;
        set.invoke(token,p,current-amount);
        return true;
    }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(args.length>0 && args[0].equalsIgnoreCase("reload")){
            if(!sender.hasPermission("endmccosmetics.admin")){tell(sender,"<red>Bạn không có quyền.");return true;}
            reloadConfig(); tell(sender,"<green>Đã tải lại cấu hình cosmetics.");return true;
        }
        if(!(sender instanceof Player p)){tell(sender,"<red>Lệnh này chỉ dành cho người chơi.");return true;}
        if(args.length>0 && args[0].equalsIgnoreCase("toggle")){
            UUID id=p.getUniqueId(); if(!disabled.add(id))disabled.remove(id);
            savePlayers(); tell(p,disabled.contains(id)?"<yellow>Hiệu ứng đã tắt.":"<green>Hiệu ứng đã bật.");return true;
        }
        int page=0;
        if(args.length>0 && args[0].matches("\\d+"))page=Math.max(0,Integer.parseInt(args[0])-1);
        openMenu(p,page);return true;
    }
    private void openMenu(Player p,int page){
        owned.computeIfAbsent(p.getUniqueId(), k -> new HashSet<>()).add("snowburst");
        List<String> ids=effectIds(); int pages=Math.max(1,(ids.size()+44)/45); page=Math.max(0,Math.min(page,pages-1));
        Component title=text(getConfig().getString("settings.menu-title","<gradient:#171022:#633B83>✦ ENDMC KILL COSMETICS ✦</gradient>"));
        Inventory inv=Bukkit.createInventory(null,54,title);
        for(int i=0;i<45;i++){
            int idx=page*45+i;if(idx>=ids.size())break;
            String id=ids.get(idx),path="effects."+id+".";
            Material mat=material(getConfig().getString(path+"icon","NETHER_STAR"),Material.NETHER_STAR);
            ItemStack item=new ItemStack(mat);ItemMeta meta=item.getItemMeta();
            meta.displayName(text("<!italic>"+getConfig().getString(path+"name",id)));
            boolean has=owned.getOrDefault(p.getUniqueId(),Set.of()).contains(id);
            boolean wearing=id.equals(equipped.getOrDefault(p.getUniqueId(),getConfig().getString("settings.default-effect","snowburst")));
            double price=id.equals("snowburst")?0:getConfig().getDouble(path+"price",0);
            List<Component> lore=new ArrayList<>();
            lore.add(text("<gray>"+getConfig().getString(path+"description","Kill cosmetic")));
            lore.add(text("<dark_gray> "));
            lore.add(text(has?"<green>Đã sở hữu</green>":"<yellow>Giá: <gold>"+format(price)+" Token</gold></yellow>"));
            lore.add(text(wearing?"<aqua>Đang trang bị</aqua>":has?"<green>Nhấn trái để trang bị</green>":"<yellow>Nhấn trái để mua</yellow>"));
            lore.add(text("<gray>Nhấn phải để xem thử</gray>"));
            meta.lore(lore);meta.getPersistentDataContainer().set(effectKey,PersistentDataType.STRING,id);item.setItemMeta(meta);inv.setItem(i,item);
        }
        inv.setItem(45,button(Material.ARROW,"<yellow>Trang trước</yellow>","page",page-1));
        inv.setItem(49,button(disabled.contains(p.getUniqueId())?Material.GRAY_DYE:Material.LIME_DYE,disabled.contains(p.getUniqueId())?"<red>Cosmetics OFF</red>":"<green>Cosmetics ON</green>","toggle",page));
        inv.setItem(50,button(Material.GOLD_INGOT,"<gold>Token: "+safeBalance(p)+"</gold>","balance",page));
        inv.setItem(53,button(Material.ARROW,"<yellow>Trang sau</yellow>","page",page+1));
        p.openInventory(inv);
    }
    private ItemStack button(Material m,String name,String action,int value){
        ItemStack it=new ItemStack(m);ItemMeta meta=it.getItemMeta();meta.displayName(text(name));
        meta.getPersistentDataContainer().set(pageKey,PersistentDataType.STRING,action+":"+value);it.setItemMeta(meta);return it;
    }
    private String safeBalance(Player p){try{return format(balance(p));}catch(Exception e){return "N/A";}}
    private String format(double n){return n==Math.rint(n)?Long.toString((long)n):String.format(Locale.US,"%.2f",n);}
    private Material material(String name,Material fallback){try{return Material.valueOf(name.toUpperCase(Locale.ROOT));}catch(Exception e){return fallback;}}
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player p))return;
        if(!e.getView().title().equals(text(getConfig().getString("settings.menu-title","<gradient:#171022:#633B83>✦ ENDMC KILL COSMETICS ✦</gradient>"))))return;
        e.setCancelled(true);if(e.getRawSlot()<0||e.getRawSlot()>=54)return;
        ItemStack item=e.getCurrentItem();if(item==null||!item.hasItemMeta())return;
        String nav=item.getItemMeta().getPersistentDataContainer().get(pageKey,PersistentDataType.STRING);
        if(nav!=null){
            String[] parts=nav.split(":");String action=parts[0];int value=Integer.parseInt(parts[1]);
            if(action.equals("page"))openMenu(p,value);
            else if(action.equals("toggle")){if(!disabled.add(p.getUniqueId()))disabled.remove(p.getUniqueId());savePlayers();openMenu(p,value);}
            return;
        }
        String id=item.getItemMeta().getPersistentDataContainer().get(effectKey,PersistentDataType.STRING);
        if(id==null||!effectIds().contains(id))return;
        if(e.getClick().isRightClick()){
            if(getConfig().getBoolean("settings.allow-preview",true))playEffect(id,p.getLocation(),true);
            return;
        }
        Set<String> set=owned.computeIfAbsent(p.getUniqueId(),k->new HashSet<>());
        if(!set.contains(id)){
            double price=id.equals("snowburst")?0:getConfig().getDouble("effects."+id+".price",0);
            try{
                if(!charge(p,price)){tell(p,"<red>Không đủ Token hoặc HynelToken chưa sẵn sàng.");return;}
                set.add(id);savePlayers();tell(p,"<green>Mua thành công <white>"+getConfig().getString("effects."+id+".name",id)+"</white> với <gold>"+format(price)+" Token</gold>.");
            }catch(Exception ex){getLogger().warning("Token purchase failed for "+p.getName()+": "+ex.getMessage());tell(p,"<red>Không thể xử lý giao dịch. Token chưa bị trừ.");return;}
        }else{
            equipped.put(p.getUniqueId(),id);savePlayers();tell(p,"<green>Đã trang bị "+getConfig().getString("effects."+id+".name",id)+".");
        }
        openMenu(p,0);
    }
    @EventHandler public void drag(InventoryDragEvent e){
        if(e.getView().title().equals(text(getConfig().getString("settings.menu-title","<gradient:#171022:#633B83>✦ ENDMC KILL COSMETICS ✦</gradient>"))))e.setCancelled(true);
    }
    @EventHandler public void death(PlayerDeathEvent e){
        Player victim=e.getEntity(),killer=victim.getKiller();
        if(killer==null||killer.equals(victim)||disabled.contains(killer.getUniqueId()))return;
        String id=equipped.getOrDefault(killer.getUniqueId(),getConfig().getString("settings.default-effect","snowburst"));
        if(!id.equals("snowburst") && !owned.getOrDefault(killer.getUniqueId(),Set.of()).contains(id))return;
        playEffect(id,victim.getLocation().add(0,0.1,0),false);
    }
    private void playEffect(String id,Location origin,boolean preview){
        int max=Math.max(1,getConfig().getInt("settings.max-active-effects",6));
        if(activeCount>=max||origin.getWorld()==null)return;
        String path="effects."+id+"."; World world=origin.getWorld();
        try{world.playSound(origin,Sound.valueOf(getConfig().getString(path+"sound","ENTITY_PLAYER_LEVELUP")),preview?0.5f:0.85f,1f);}
        catch(Exception ignored){world.playSound(origin,Sound.ENTITY_PLAYER_LEVELUP,0.6f,1.2f);}
        activeCount++;
        BukkitRunnable task=new BukkitRunnable(){int tick=0;final Random r=new Random();
            final int duration=Math.max(6,getConfig().getInt("settings.effect-duration-ticks",24));
            final int budget=Math.max(4,getConfig().getInt("settings.max-particles-per-tick",28));
            final Particle particle=particle(getConfig().getString(path+"particle","END_ROD"));
            @Override public void run(){
                if(tick>=duration||origin.getWorld()==null){finish();return;}
                animate(world,origin,tick,duration,budget,particle,getConfig().getString(path+"animation","burst"),r);
                tick++;
            }
            void finish(){cancel();active.remove(this);activeCount=Math.max(0,activeCount-1);}
        };
        active.add(task);task.runTaskTimer(this,0L,1L);
    }
    private Particle particle(String name){try{return Particle.valueOf(name.toUpperCase(Locale.ROOT));}catch(Exception e){return Particle.END_ROD;}}
    private void animate(World w,Location o,int t,int duration,int budget,Particle p,String mode,Random r){
        int n=Math.min(budget,24);double progress=t/(double)duration;
        if(mode.equals("snowburst")){
            int count=Math.min(12,Math.max(1,budget/4));
            for(int i=0;i<count;i++){
                double a=2*Math.PI*i/count+t*.13;Vector v=new Vector(Math.cos(a)*(.18+t*.012),.23+(i%3)*.035,Math.sin(a)*(.18+t*.012));
                Location at=o.clone().add(0,.2,0);
                for(int s=0;s<4;s++){at.add(v.clone().multiply(.32));v.setY(v.getY()-.065);if(at.getBlock().getType().isSolid())break;
                    w.spawnParticle(Particle.ITEM,at,1,0,0,0,0,new ItemStack(Material.SNOWBALL));}
            }return;
        }
        for(int i=0;i<n;i++){
            double a=2*Math.PI*i/n, radius=.15+progress*1.35;
            double x=0,y=.25,z=0;
            switch(mode){
                case "ring" -> {x=Math.cos(a)*radius;z=Math.sin(a)*radius;y=.2;}
                case "spiral","vortex","helix" -> {double q=a+t*.32;x=Math.cos(q)*(.25+progress);z=Math.sin(q)*(.25+progress);y=progress*1.8;}
                case "column" -> {x=Math.cos(a)*.45;z=Math.sin(a)*.45;y=progress*2;}
                case "wave" -> {x=Math.cos(a)*radius;z=Math.sin(a)*radius;y=.3+Math.sin(a*3+t*.35)*.45;}
                case "star" -> {double rr=radius*(i%2==0?1:.38);x=Math.cos(a)*rr;z=Math.sin(a)*rr;y=.3+progress;}
                case "fountain" -> {x=Math.cos(a)*progress;z=Math.sin(a)*progress;y=progress*1.8;}
                case "orbit" -> {double q=a+t*.24;x=Math.cos(q)*1.05;z=Math.sin(q)*1.05;y=.8+Math.sin(q*2)*.45;}
                case "cross" -> {double q=(i%4)*Math.PI/2;x=Math.cos(q)*radius;z=Math.sin(q)*radius;y=.25+progress*.5;}
                case "shards" -> {x=Math.cos(a)*radius;z=Math.sin(a)*radius;y=.2+Math.abs(Math.sin(a*2))*progress*1.6;}
                case "thunder" -> {x=(r.nextDouble()-.5)*.8;z=(r.nextDouble()-.5)*.8;y=r.nextDouble()*1.8;}
                case "bloom","burst" -> {x=Math.cos(a)*radius*r.nextDouble();z=Math.sin(a)*radius*r.nextDouble();y=r.nextDouble()*1.4;}
                default -> {x=Math.cos(a)*radius;z=Math.sin(a)*radius;y=.2+progress;}
            }
            w.spawnParticle(p,o.clone().add(x,y,z),1,0,0,0,0);
        }
    }
    private void loadPlayers(){
        playerFile=new File(getDataFolder(),"players.yml");playerData=org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(playerFile);
        for(String raw:playerData.getKeys(false))try{
            UUID id=UUID.fromString(raw);String eq=playerData.getString(raw+".equipped","snowburst");
            if(getConfig().isConfigurationSection("effects."+eq))equipped.put(id,eq);
            Set<String> set=new HashSet<>(playerData.getStringList(raw+".owned"));set.retainAll(effectIds());set.add("snowburst");owned.put(id,set);
            if(playerData.getBoolean(raw+".disabled",false))disabled.add(id);
        }catch(IllegalArgumentException ex){getLogger().warning("Skipped invalid profile "+raw);}
        owned.computeIfAbsent(new UUID(0,0),k->new HashSet<>());owned.remove(new UUID(0,0));
    }
    private void savePlayers(){
        if(playerFile==null)return;
        Set<UUID> all=new HashSet<>(equipped.keySet());all.addAll(owned.keySet());all.addAll(disabled);
        for(UUID id:all){playerData.set(id+".equipped",equipped.getOrDefault(id,"snowburst"));playerData.set(id+".owned",new ArrayList<>(owned.getOrDefault(id,Set.of("snowburst"))));playerData.set(id+".disabled",disabled.contains(id));}
        try{playerData.save(playerFile);}catch(IOException ex){getLogger().severe("Could not save players.yml: "+ex.getMessage());}
    }
}
