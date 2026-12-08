package site.hynel.hlt;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public final class HLTPlaceholders extends PlaceholderExpansion {
    private final HLTPlugin plugin;

    public HLTPlaceholders(HLTPlugin plugin) {
        this.plugin = plugin;
    }

    @Override public @NotNull String getIdentifier() { return "hlt"; }
    @Override public @NotNull String getAuthor() { return "Hynel"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("rating")) return "1000";
        if (params.equalsIgnoreCase("kills")) return "0";
        if (params.equalsIgnoreCase("deaths")) return "0";
        if (params.equalsIgnoreCase("kd")) return "0.00";
        if (params.equalsIgnoreCase("tier")) return "ROOKIE";
        if (params.equalsIgnoreCase("tier_color")) return "§7";
        if (params.equalsIgnoreCase("icon")) return plugin.getConfig().getString("customization.default-icon", "⚔");
        if (params.equalsIgnoreCase("color")) return "§f";
        return null;
    }
}
