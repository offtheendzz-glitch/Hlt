package site.endmc.ranks;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class EndMCRanksExpansion extends PlaceholderExpansion {
    private final EndMCRanks plugin;

    public EndMCRanksExpansion(EndMCRanks plugin) {
        this.plugin = plugin;
    }

    @Override public @NotNull String getIdentifier() { return "endmcgradient"; }
    @Override public @NotNull String getAuthor() { return "ENDMC"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";
        String group = plugin.getGroup(player);
        return switch (params.toLowerCase()) {
            case "prefix", "tagprefix" -> plugin.renderer().prefix(group);
            case "name", "tagname" -> plugin.renderer().name(group, player);
            case "group" -> group;
            case "hlt" -> plugin.renderer().hlt(player);
            default -> null;
        };
    }
}
