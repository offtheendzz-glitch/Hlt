package site.endmc.cosmetics.token;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import java.lang.reflect.Method;

public final class TokenBridge {
    private final JavaPlugin plugin;
    public TokenBridge(JavaPlugin plugin) { this.plugin = plugin; }
    private Object tokenPlugin() {
        String name = plugin.getConfig().getString("settings.token-plugin-name", "ENDMC-Token-Premium");
        Plugin p = Bukkit.getPluginManager().getPlugin(name);
        if (p == null || !p.isEnabled()) p = Bukkit.getPluginManager().getPlugin("HynelToken");
        return p != null && p.isEnabled() ? p : null;
    }
    public double balance(OfflinePlayer player) throws Exception {
        Object p = tokenPlugin(); if (p == null) throw new IllegalStateException("Token plugin not found");
        String method = plugin.getConfig().getString("settings.token-methods.balance", "getTokenBalance");
        Method m = p.getClass().getMethod(method, OfflinePlayer.class);
        return ((Number)m.invoke(p, player)).doubleValue();
    }
    public void setBalance(OfflinePlayer player, double amount) throws Exception {
        Object p = tokenPlugin(); if (p == null) throw new IllegalStateException("Token plugin not found");
        String method = plugin.getConfig().getString("settings.token-methods.set-balance", "setTokenBalance");
        Method m = p.getClass().getMethod(method, OfflinePlayer.class, double.class);
        m.invoke(p, player, amount);
    }
    public boolean available() { return tokenPlugin() != null; }
}
