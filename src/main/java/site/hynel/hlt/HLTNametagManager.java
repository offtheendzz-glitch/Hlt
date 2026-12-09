package site.hynel.hlt;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Displays only the HLT line. TAB remains responsible for rank, player name and other nametag rows. */
public final class HLTNametagManager implements Listener {
    private final HLTPlugin plugin;
    private final Map<UUID, TextDisplay> displays = new HashMap<>();
    private final NamespacedKey markerKey;
    private BukkitTask task;

    public HLTNametagManager(HLTPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "nametag_display");
    }

    public void start() {
        removeStaleDisplays();
        if (!enabled()) return;
        for (Player player : Bukkit.getOnlinePlayers()) create(player);
        long period = Math.max(2L, plugin.getConfig().getLong("nametag.update-ticks", 5L));
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!enabled()) {
                removeAll();
                return;
            }
            for (Player player : Bukkit.getOnlinePlayers()) update(player);
        }, 1L, period);
    }

    public void stop() {
        if (task != null) task.cancel();
        removeAll();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> create(event.getPlayer()), 10L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remove(event.getPlayer().getUniqueId());
    }

    public void refresh(Player player) {
        if (player != null && player.isOnline()) update(player);
    }

    public void refreshAll() {
        if (!enabled()) {
            removeAll();
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) update(player);
    }

    private boolean enabled() {
        return plugin.getConfig().getBoolean("nametag.enabled", true);
    }

    private void create(Player player) {
        if (!enabled() || !player.isOnline()) return;
        remove(player.getUniqueId());
        TextDisplay display = player.getWorld().spawn(player.getLocation(), TextDisplay.class, entity -> {
            entity.setPersistent(false);
            entity.setInvulnerable(true);
            entity.setGravity(false);
            entity.setBillboard(org.bukkit.entity.Display.Billboard.CENTER);
            entity.setSeeThrough(plugin.getConfig().getBoolean("nametag.see-through", true));
            entity.setShadowed(plugin.getConfig().getBoolean("nametag.shadow", true));
            entity.setDefaultBackground(false);
            entity.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0));
            entity.setAlignment(TextDisplay.TextAlignment.CENTER);
            entity.getPersistentDataContainer().set(markerKey, PersistentDataType.BYTE, (byte) 1);
        });
        displays.put(player.getUniqueId(), display);
        update(player);
    }

    private void update(Player player) {
        if (!player.isOnline()) return;
        if (!enabled()) {
            remove(player.getUniqueId());
            return;
        }
        TextDisplay display = displays.get(player.getUniqueId());
        if (display == null || !display.isValid()) {
            create(player);
            display = displays.get(player.getUniqueId());
            if (display == null) return;
        }

        Location target = player.getLocation().clone().add(0,
            plugin.getConfig().getDouble("nametag.height", 1.85), 0);
        if (!display.getWorld().equals(player.getWorld())) display.teleport(target);
        else display.teleport(target);

        PlayerData data = plugin.data().get(player.getUniqueId());
        String format = plugin.getConfig().getString("tab.hlt-format", "&f{icon} HLT {color}{tier}");
        String icon = data.icon == null || data.icon.isBlank() ? "🗡" : data.icon;
        String color = plugin.tierColor(data.rating);
        String rendered = format.replace("{icon}", icon)
            .replace("{color}", color)
            .replace("{tier}", plugin.tierName(data.rating))
            .replace("{rating}", String.valueOf(data.rating))
            .replace("{kills}", String.valueOf(data.kills));
        Component component = LegacyComponentSerializer.legacySection()
            .deserialize(HLTPlugin.color(rendered));
        display.setText(LegacyComponentSerializer.legacySection().serialize(component));
    }

    private void remove(UUID uuid) {
        TextDisplay display = displays.remove(uuid);
        if (display != null && display.isValid()) display.remove();
    }

    private void removeAll() {
        for (UUID uuid : displays.keySet().toArray(new UUID[0])) remove(uuid);
        removeStaleDisplays();
    }

    private void removeStaleDisplays() {
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(TextDisplay.class).stream()
                .filter(entity -> entity.getPersistentDataContainer().has(markerKey, PersistentDataType.BYTE))
                .forEach(TextDisplay::remove);
        }
    }
}
