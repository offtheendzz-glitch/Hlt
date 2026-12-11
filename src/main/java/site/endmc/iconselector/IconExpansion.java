package site.endmc.iconselector;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public final class IconExpansion extends PlaceholderExpansion {
    private final ENDMCIconSelector plugin;

    public IconExpansion(ENDMCIconSelector plugin) {
        this.plugin = plugin;
    }

    @Override public String getIdentifier() { return "endmcicon"; }
    @Override public String getAuthor() { return "ENDMC"; }
    @Override public String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    // Returns a plain-text identifier, not an inline rendered item texture.
    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) return "";
        String selected = plugin.getSelectedIcon(player);
        return switch (params.toLowerCase()) {
            case "icon", "name" -> selected.equals("NONE") ? "" : selected;
            case "key" -> selected.toLowerCase();
            default -> null;
        };
    }
}
