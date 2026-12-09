package site.hynel.hlt;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public final class HLTPlaceholders extends PlaceholderExpansion {
    private final HLTPlugin plugin;

    public HLTPlaceholders(HLTPlugin plugin) { this.plugin = plugin; }

    @Override public @NotNull String getIdentifier() { return "hlt"; }
    @Override public @NotNull String getAuthor() { return "ENDMC"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";
        PlayerData d = plugin.data().get(player.getUniqueId());
        return switch (params.toLowerCase(java.util.Locale.ROOT)) {
            case "rating" -> String.valueOf(d.rating);
            case "kills" -> String.valueOf(d.kills);
            case "deaths" -> String.valueOf(d.deaths);
            case "kd" -> String.format(java.util.Locale.US, "%.2f", d.kd());
            case "streak" -> String.valueOf(d.streak);
            case "beststreak" -> String.valueOf(d.bestStreak);
            case "tier" -> plugin.tierName(d.rating);
            case "tier_color" -> plugin.tierColor(d.rating);
            case "icon" -> d.icon == null || d.icon.isBlank() ? "🗡" : d.icon;
            case "color" -> HLTPlugin.hex(d.color);
            // One ready-to-use TAB line. Add this placeholder as a new line below the money line.
            case "display", "line" -> display(d);
            default -> null;
        };
    }

    private String display(PlayerData data) {
        String icon = data.icon == null || data.icon.isBlank() ? "🗡" : data.icon;
        String color = plugin.tierColor(data.rating);
        String format = plugin.getConfig().getString("tab.hlt-format", "&f{icon} HLT {color}{tier}");
        return HLTPlugin.color(format
            .replace("{icon}", icon)
            .replace("{color}", color)
            .replace("{tier}", plugin.tierName(data.rating))
            .replace("{rating}", String.valueOf(data.rating))
            .replace("{kills}", String.valueOf(data.kills)));
    }
}
