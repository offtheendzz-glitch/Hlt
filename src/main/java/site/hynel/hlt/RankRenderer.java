package site.endmc.ranks;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class RankRenderer {
    private final EndMCRanks plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();
    private final LegacyComponentSerializer legacy =
            LegacyComponentSerializer.builder().hexColors().useUnusualXRepeatedCharacterHexFormat().build();

    public RankRenderer(EndMCRanks plugin) {
        this.plugin = plugin;
    }

    private String rankValue(String group, String key, String fallback) {
        return plugin.getConfig().getString("ranks." + group + "." + key,
                plugin.getConfig().getString("ranks." +
                        plugin.getConfig().getString("settings.default-group", "default") + "." + key, fallback));
    }

    public Component componentPrefix(String group) {
        return mini.deserialize(rankValue(group, "prefix", "<gray>[MEMBER]</gray>"));
    }

    public Component componentName(String group, Player player) {
        String value = rankValue(group, "name", "<white>%player%</white>")
                .replace("%player%", player.getName());
        return mini.deserialize(value);
    }

    public String prefix(String group) {
        return legacy.serialize(componentPrefix(group));
    }

    public String name(String group, Player player) {
        return legacy.serialize(componentName(group, player));
    }

    public String hlt(Player player) {
        if (!plugin.getConfig().getBoolean("hlt.enabled", true)) return "";
        String value = plugin.getConfig().getString("hlt.format", "");
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            value = PlaceholderAPI.setPlaceholders(player, value);
        }
        return legacy.serialize(mini.deserialize(value));
    }

    public String toLegacy(String miniMessageText) {
        // Replace the chat message token with escaped plain text before parsing markup.
        return legacy.serialize(mini.deserialize(miniMessageText));
    }
}
