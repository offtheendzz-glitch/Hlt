package net.offtheend;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class OffTheEndPlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    private NPCRegistry registry;
    private File ownersFile;
    private YamlConfiguration owners;
    private final Map<UUID, Long> createCooldowns = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!Bukkit.getPluginManager().isPluginEnabled("Citizens")) {
            getLogger().severe("Citizens is required. Disabling OffTheEnd.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        registry = CitizensAPI.getNPCRegistry();
        ownersFile = new File(getDataFolder(), "owners.yml");
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        owners = YamlConfiguration.loadConfiguration(ownersFile);
        Objects.requireNonNull(getCommand("offtheend")).setExecutor(this);
        Objects.requireNonNull(getCommand("offtheend")).setTabCompleter(this);
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("OffTheEnd enabled. Citizens NPC integration ready.");
    }

    @Override
    public void onDisable() {
        saveOwners();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) return list(sender);
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be used in-game.");
            return true;
        }
        if (!player.hasPermission("offtheend.use")) {
            msg(player, "&cBạn không có quyền dùng lệnh này.");
            return true;
        }

        switch (sub) {
            case "create" -> create(player, args);
            case "remove" -> remove(player, args);
            case "skin" -> changeSkin(player, args);
            case "rename" -> rename(player, args);
            case "stand" -> stand(player, args);
            case "follow" -> follow(player, args);
            case "totem" -> totem(player, args);
            case "hp" -> health(player, args);
            default -> help(player);
        }
        return true;
    }

    private void create(Player player, String[] args) {
        if (args.length < 3) {
            msg(player, "&eDùng: /offtheend create <tên> <skin-player>");
            return;
        }
        long now = System.currentTimeMillis();
        long cooldown = getConfig().getLong("create-cooldown-seconds", 5) * 1000L;
        long previous = createCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - previous < cooldown && !player.hasPermission("offtheend.admin")) {
            msg(player, "&cBạn đang tạo NPC quá nhanh. Chờ một chút nhé.");
            return;
        }
        int max = getConfig().getInt("max-npcs-per-player", 2);
        List<NPC> mine = ownedBy(player.getUniqueId());
        if (!player.hasPermission("offtheend.admin") && mine.size() >= max) {
            msg(player, "&cBạn đã đạt giới hạn " + max + " NPC.");
            return;
        }

        String npcName = ChatColor.translateAlternateColorCodes('&', args[1]);
        String skinName = args[2];
        if (npcName.length() > 32 || skinName.length() > 16) {
            msg(player, "&cTên NPC tối đa 32 ký tự, tên skin tối đa 16 ký tự.");
            return;
        }
        NPC npc = registry.createNPC(org.bukkit.entity.EntityType.PLAYER, npcName);
        npc.setProtected(false);
        npc.data().setPersistent(NPC.Metadata.NAMEPLATE_VISIBLE, true);
        npc.data().setPersistent(NPC.Metadata.REMOVE_FROM_PLAYERLIST, true);
        npc.spawn(player.getLocation());
        npc.getOrAddTrait(SkinTrait.class).setSkinName(skinName, true);
        owners.set("owners." + npc.getId(), player.getUniqueId().toString());
        saveOwners();
        createCooldowns.put(player.getUniqueId(), now);

        setHealth(npc, getConfig().getDouble("default-health", 2048.0));
        if (getConfig().getBoolean("totem-enabled-by-default", true)) equipTotem(npc);
        msg(player, "&aĐã tạo NPC &d" + npcName + " &7(ID: &f" + npc.getId() + "&7), skin: &f" + skinName);
    }

    private void remove(Player player, String[] args) {
        NPC npc = findNpc(player, args, 1);
        if (npc == null) return;
        npc.destroy();
        owners.set("owners." + npc.getId(), null);
        saveOwners();
        msg(player, "&aĐã xóa NPC ID " + npc.getId() + ".");
    }

    private void changeSkin(Player player, String[] args) {
        if (args.length < 3) {
            msg(player, "&eDùng: /offtheend skin <id> <skin-player>");
            return;
        }
        NPC npc = findNpcById(player, args[1]);
        if (npc == null) return;
        npc.getOrAddTrait(SkinTrait.class).setSkinName(args[2], true);
        msg(player, "&aĐã đổi skin NPC " + npc.getId() + " thành " + args[2] + ".");
    }

    private void rename(Player player, String[] args) {
        if (args.length < 3) {
            msg(player, "&eDùng: /offtheend rename <id> <tên-mới>");
            return;
        }
        NPC npc = findNpcById(player, args[1]);
        if (npc == null) return;
        String name = ChatColor.translateAlternateColorCodes('&', String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
        if (name.length() > 32) {
            msg(player, "&cTên tối đa 32 ký tự.");
            return;
        }
        npc.setName(name);
        msg(player, "&aĐã đổi tên NPC " + npc.getId() + ".");
    }

    private void stand(Player player, String[] args) {
        NPC npc = findNpc(player, args, 1);
        if (npc == null) return;
        npc.getNavigator().cancelNavigation();
        msg(player, "&aNPC đã dừng và đứng yên.");
    }

    private void follow(Player player, String[] args) {
        NPC npc = findNpc(player, args, 1);
        if (npc == null) return;
        npc.getNavigator().setTarget(player, true);
        msg(player, "&aNPC đang đi theo bạn.");
    }

    private void totem(Player player, String[] args) {
        if (args.length < 3) {
            msg(player, "&eDùng: /offtheend totem <id> <on|off>");
            return;
        }
        NPC npc = findNpcById(player, args[1]);
        if (npc == null) return;
        boolean enabled = args[2].equalsIgnoreCase("on");
        npc.data().setPersistent("offtheend-totem", enabled);
        if (enabled) equipTotem(npc);
        else if (npc.isSpawned() && npc.getEntity() instanceof Player bot) {
            bot.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
        }
        msg(player, enabled ? "&aĐã bật Totem." : "&cĐã tắt Totem.");
    }

    private void health(Player player, String[] args) {
        if (args.length < 3) {
            msg(player, "&eDùng: /offtheend hp <id> <số-máu>");
            return;
        }
        NPC npc = findNpcById(player, args[1]);
        if (npc == null) return;
        try {
            double hp = Double.parseDouble(args[2]);
            if (!Double.isFinite(hp) || hp < 1 || hp > 2048) throw new NumberFormatException();
            npc.data().setPersistent("offtheend-max-health", hp);
            setHealth(npc, hp);
            msg(player, "&aĐã đặt máu NPC thành " + hp + ".");
        } catch (NumberFormatException ex) {
            msg(player, "&cMáu phải từ 1 đến 2048.");
        }
    }

    private boolean list(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Use this command in-game.");
            return true;
        }
        List<NPC> mine = ownedBy(player.getUniqueId());
        msg(player, "&dNPC của bạn: &f" + mine.size() + "&7/&f" + getConfig().getInt("max-npcs-per-player", 2));
        for (NPC npc : mine) msg(player, "&7- ID &f" + npc.getId() + " &7| &f" + npc.getName());
        return true;
    }

    private NPC findNpc(Player player, String[] args, int index) {
        if (args.length <= index) {
            msg(player, "&eDùng: /offtheend remove|stand|follow <id>");
            return null;
        }
        return findNpcById(player, args[index]);
    }

    private NPC findNpcById(Player player, String rawId) {
        try {
            NPC npc = registry.getById(Integer.parseInt(rawId));
            if (npc == null || !npc.isSpawned()) {
                msg(player, "&cKhông tìm thấy NPC đang hoạt động.");
                return null;
            }
            if (!isAdmin(player) && !isOwner(npc, player.getUniqueId())) {
                msg(player, "&cBạn chỉ được quản lý NPC của mình.");
                return null;
            }
            return npc;
        } catch (NumberFormatException ex) {
            msg(player, "&cID NPC không hợp lệ.");
            return null;
        }
    }

    private List<NPC> ownedBy(UUID uuid) {
        List<NPC> result = new ArrayList<>();
        for (NPC npc : registry) {
            if (isOwner(npc, uuid)) result.add(npc);
        }
        return result;
    }

    private boolean isOwner(NPC npc, UUID uuid) {
        return uuid.toString().equals(owners.getString("owners." + npc.getId()));
    }

    private boolean isAdmin(Player player) {
        return player.hasPermission("offtheend.admin");
    }

    private void setHealth(NPC npc, double amount) {
        if (npc.isSpawned() && npc.getEntity() instanceof Player bot) {
            var attribute = bot.getAttribute(Attribute.MAX_HEALTH);
            if (attribute != null) {
                attribute.setBaseValue(amount);
                bot.setHealth(amount);
            }
        }
    }

    private void equipTotem(NPC npc) {
        if (npc.isSpawned() && npc.getEntity() instanceof Player bot) {
            bot.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));
        }
    }

    @EventHandler
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player bot)) return;
        NPC npc = registry.getNPC(bot);
        if (npc == null || !npc.data().get("offtheend-totem", getConfig().getBoolean("totem-enabled-by-default", true))) return;
        Bukkit.getScheduler().runTask(this, () -> {
            if (npc.isSpawned() && npc.getEntity() instanceof Player current) {
                equipTotem(npc);
                double hp = npc.data().get("offtheend-max-health", getConfig().getDouble("default-health", 2048.0));
                var attribute = current.getAttribute(Attribute.MAX_HEALTH);
                if (attribute != null) {
                    attribute.setBaseValue(hp);
                    current.setHealth(Math.min(hp, attribute.getValue()));
                }
            }
        });
    }

    private void saveOwners() {
        try { owners.save(ownersFile); }
        catch (IOException e) { getLogger().severe("Could not save owners.yml: " + e.getMessage()); }
    }

    private void help(CommandSender sender) {
        sender.sendMessage(color("&d&lOffTheEnd &7- Player Training NPC"));
        sender.sendMessage(color("&f/offtheend create <tên> <skin-player> &7- tạo NPC (tối đa 2/người)"));
        sender.sendMessage(color("&f/offtheend list &7- xem NPC của bạn"));
        sender.sendMessage(color("&f/offtheend remove <id> &7- xóa NPC"));
        sender.sendMessage(color("&f/offtheend rename <id> <tên> &7- đổi tên"));
        sender.sendMessage(color("&f/offtheend skin <id> <player> &7- đổi skin"));
        sender.sendMessage(color("&f/offtheend stand <id> &7- đứng yên"));
        sender.sendMessage(color("&f/offtheend follow <id> &7- đi theo bạn"));
        sender.sendMessage(color("&f/offtheend totem <id> <on|off> &7- Totem"));
        sender.sendMessage(color("&f/offtheend hp <id> <1-2048> &7- máu NPC"));
    }

    private String color(String text) { return ChatColor.translateAlternateColorCodes('&', text); }
    private void msg(CommandSender sender, String text) { sender.sendMessage(color(text)); }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return starts(List.of("help", "create", "list", "remove", "rename", "skin", "stand", "follow", "totem", "hp"), args[0]);
        if (args.length == 3 && args[0].equalsIgnoreCase("create")) return null;
        if (args.length == 4 && args[0].equalsIgnoreCase("totem")) return starts(List.of("on", "off"), args[3]);
        return Collections.emptyList();
    }

    private List<String> starts(List<String> values, String prefix) {
        return values.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))).toList();
    }
}
