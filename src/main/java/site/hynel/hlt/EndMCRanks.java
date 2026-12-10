package site.endmc.ranks;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class EndMCRanks extends JavaPlugin implements Listener {
    private LuckPerms luckPerms;
    private RankRenderer renderer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        setupLuckPerms();

        renderer = new RankRenderer(this);
        Bukkit.getPluginManager().registerEvents(this, this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new EndMCRanksExpansion(this).register();
            getLogger().info("PlaceholderAPI expansion registered.");
        } else {
            getLogger().warning("PlaceholderAPI not found; TAB placeholders will be unavailable.");
        }
        getLogger().info("ENDMC-Ranks enabled. LuckPerms permissions remain untouched.");
    }

    private void setupLuckPerms() {
        try {
            RegisteredServiceProvider<LuckPerms> provider =
                    Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (provider != null) luckPerms = provider.getProvider();
        } catch (IllegalStateException ignored) {
            // LuckPerms may not be installed; default group will be used.
        }
    }

    public String getGroup(Player player) {
        if (luckPerms != null) {
            try {
                var user = luckPerms.getUserManager().getUser(player.getUniqueId());
                if (user != null && user.getPrimaryGroup() != null) {
                    return user.getPrimaryGroup().toLowerCase();
                }
            } catch (Exception ignored) {
                // User data may not be loaded yet.
            }
        }
        return getConfig().getString("settings.default-group", "default").toLowerCase();
    }

    public RankRenderer renderer() {
        return renderer;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!getConfig().getBoolean("settings.chat-format-enabled", true)) return;
        String group = getGroup(event.getPlayer());
        String prefix = renderer.prefix(group);
        String name = renderer.name(group, event.getPlayer());
        String hlt = renderer.hlt(event.getPlayer());

        // Keep player chat text plain; never parse user messages as MiniMessage.
        // %2$s is the message argument in Bukkit's legacy chat formatter.
        String separator = getConfig().getString("settings.chat-separator", " §8: §f");
        event.setFormat(prefix + " " + name + (hlt.isBlank() ? "" : " " + hlt)
                + separator + "%2$s");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("endmcgradient.admin")) {
            sender.sendMessage("§cBạn không có quyền.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage("§bENDMC Gradient §7- /endmcgradient reload");
            sender.sendMessage("§7LPC/TAB: %endmcgradient_prefix% %endmcgradient_name% %endmcgradient_hlt%");
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage("§aĐã tải lại ENDMC Gradient.");
            return true;
        }
        if (args[0].equalsIgnoreCase("preview")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Preview chỉ dùng trong game.");
                return true;
            }
            String group = getGroup(player);
            player.sendMessage(renderer.componentPrefix(group)
                    .append(net.kyori.adventure.text.Component.text(" "))
                    .append(renderer.componentName(group, player))
                    .append(net.kyori.adventure.text.Component.text("  HLT preview")));
            return true;
        }
        sender.sendMessage("§cLệnh không hợp lệ. Dùng /endmcgradient reload");
        return true;
    }
}
