package net.endmc.gradient;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class ENDMCGradient extends JavaPlugin {
    private LuckPerms luckPerms;
    private ChatRendererListener chatRenderer;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            this.luckPerms = LuckPermsProvider.get();
        } catch (IllegalStateException ex) {
            getLogger().severe("LuckPerms API is unavailable. Disabling ENDMC-Gradient.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.chatRenderer = new ChatRendererListener(this, luckPerms);
        getServer().getPluginManager().registerEvents(chatRenderer, this);
        getLogger().info("ENDMC Gradient enabled; it supplies the final chat renderer after LPC.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("endmcgradient")) return false;
        if (!sender.hasPermission("endmcgradient.admin")) {
            sender.sendMessage("§cBạn không có quyền.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage("§aĐã tải lại ENDMC-Gradient/config.yml.");
            return true;
        }
        sender.sendMessage("§eDùng: /endmcgradient reload");
        return true;
    }
}
