package net.endmc.gradient;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Locale;

final class ChatRendererListener implements Listener {
    private final ENDMCGradient plugin;
    private final LuckPerms luckPerms;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    ChatRendererListener(ENDMCGradient plugin, LuckPerms luckPerms) {
        this.plugin = plugin;
        this.luckPerms = luckPerms;
    }

    // LPC 3.7.2 registers its own renderer at normal priority.
    // MONITOR lets this addon replace only the final renderer, while keeping LPC installed.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        User user = luckPerms.getUserManager().getUser(player.getUniqueId());
        if (user == null) return;

        QueryOptions options = luckPerms.getContextManager().getQueryOptions(player);
        CachedMetaData meta = user.getCachedData().getMetaData(options);
        String prefix = safe(meta.getPrefix());
        String group = safe(user.getPrimaryGroup()).toLowerCase(Locale.ROOT);

        String prefixFormat = groupValue(group, "prefix");
        String nameFormat = groupValue(group, "name");
        String separatorFormat = plugin.getConfig().getString("chat.separator", " <#8D79A8>» ");
        String messageFormat = groupValue(group, "message");

        Component prefixComponent = render(prefixFormat, "prefix", prefix);
        Component nameComponent = render(nameFormat, "name", player.getName());
        Component separator = miniMessage.deserialize(separatorFormat);

        Component rawMessage = event.message();
        Component messageComponent;
        if (plugin.getConfig().getBoolean("allow-player-minimessage", false)
                && rawMessage instanceof TextComponent text) {
            messageComponent = miniMessage.deserialize(text.content());
        } else {
            messageComponent = rawMessage;
        }

        Component decoratedMessage = renderComponent(messageFormat, "message", messageComponent);
        Component finalMessage = prefixComponent.append(nameComponent)
                .append(separator)
                .append(decoratedMessage);

        // Preserve the normal chat audience and delivery pipeline; replace only formatting.
        event.renderer((source, sourceDisplayName, ignoredMessage, viewer) -> finalMessage);
    }

    private String groupValue(String group, String key) {
        String groupPath = "groups." + group + "." + key;
        if (plugin.getConfig().isString(groupPath)) return plugin.getConfig().getString(groupPath);
        return plugin.getConfig().getString("chat." + key, "{" + key + "}");
    }

    private Component render(String template, String key, String value) {
        return miniMessage.deserialize(template, Placeholder.unparsed(key, value));
    }

    private Component renderComponent(String template, String key, Component value) {
        return miniMessage.deserialize(template, Placeholder.component(key, value));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
