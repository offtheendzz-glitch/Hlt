package site.hynel.hlt;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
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
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HLTNametagManager implements Listener {
    private final HLTPlugin plugin;
    private final Map<UUID, TextDisplay[]> displays = new HashMap<>();
    private final NamespacedKey markerKey;
    private BukkitTask task;

    public HLTNametagManager(HLTPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "nametag_display");
    }

    public void start() {
        for (Player player : Bukkit.getOnlinePlayers()) create(player);
        long period = Math.max(2L, plugin.getConfig().getLong("settings.nametag-update-ticks", 10L));
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfig().getBoolean("nametag.enabled", true)) {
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

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> create(event.getPlayer()), 10L);
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) { remove(event.getPlayer().getUniqueId()); }

    public void refresh(Player player) { if (player != null && player.isOnline()) update(player); }
    public void refreshAll() { for (Player player : Bukkit.getOnlinePlayers()) update(player); }

    private void create(Player player) {
        if (!plugin.getConfig().getBoolean("nametag.enabled", true)) return;
        remove(player.getUniqueId());
        TextDisplay first = spawn(player, 0);
        TextDisplay second = spawn(player, 1);
        displays.put(player.getUniqueId(), new TextDisplay[]{first, second});
        update(player);
    }

    private TextDisplay spawn(Player player, int line) {
        Location location = player.getLocation().clone().add(0, plugin.getConfig().getDouble("nametag.height", 2.35)
            - line * plugin.getConfig().getDouble("nametag.line-spacing", 0.27), 0);
        TextDisplay display = player.getWorld().spawn(location, TextDisplay.class, entity -> {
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
            entity.setTransformation(new Transformation(new Vector3f(), new org.joml.Quaternionf(), new Vector3f(1.0f), new org.joml.Quaternionf()));
        });
        return display;
    }

    private void update(Player player) {
        if (!player.isOnline() || !plugin.getConfig().getBoolean("nametag.enabled", true)) return;
        TextDisplay[] pair = displays.get(player.getUniqueId());
        if (pair == null || pair[0] == null || pair[1] == null || !pair[0].isValid() || !pair[1].isValid()) {
            create(player);
            pair = displays.get(player.getUniqueId());
            if (pair == null) return;
        }
        Location base = player.getLocation();
        double height = plugin.getConfig().getDouble("nametag.height", 2.35);
        double spacing = plugin.getConfig().getDouble("nametag.line-spacing", 0.27);
        for (int i = 0; i < 2; i++) {
            TextDisplay display = pair[i];
            if (!display.getWorld().equals(player.getWorld())) display.teleport(base);
            Location target = base.clone().add(0, height - i * spacing, 0);
            display.teleport(target);
        }
        pair[0].setText(legacyString(rankAndName(player)));
        PlayerData data = plugin.data().get(player.getUniqueId());
        String format = plugin.getConfig().getString("nametag.line2-format", "&f🗡 HLT {tier}");
        String legacy = format.replace("{tier}", String.valueOf(plugin.tierLevel(data.rating)));
        pair[1].setText(legacyString(legacy(legacy, plugin.tierColor(data.rating))));
    }

    private Component rankAndName(Player player) {
        String prefix = "";
        try {
            if (Bukkit.getPluginManager().getPlugin("LuckPerms") != null) {
                LuckPerms luckPerms = LuckPermsProvider.get();
                var user = luckPerms.getUserManager().getUser(player.getUniqueId());
                if (user != null) {
                    CachedMetaData meta = user.getCachedData().getMetaData();
                    prefix = meta.getPrefix() == null ? "" : meta.getPrefix();
                }
            }
        } catch (IllegalStateException ignored) { }
        if (prefix.isBlank()) prefix = plugin.getConfig().getString("nametag.line1-fallback", "&f");
        return LegacyComponentSerializer.legacySection().deserialize(toSection(prefix + player.getName()));
    }

    private String legacyString(Component component) {
        return LegacyComponentSerializer.legacySection().serialize(component);
    }

    private Component legacy(String value, String tierColor) {
        String color = tierColor == null ? "§f" : tierColor;
        String translated = HLTPlugin.color(value);
        // Apply the configured tier color to the whole second line unless explicit formatting overrides it.
        return LegacyComponentSerializer.legacySection().deserialize(color + translated.replace("§f", ""));
    }

    private String toSection(String input) {
        return input.replace('&', '§');
    }

    private void remove(UUID uuid) {
        TextDisplay[] pair = displays.remove(uuid);
        if (pair != null) for (TextDisplay display : pair) if (display != null && display.isValid()) display.remove();
    }

    private void removeAll() {
        for (UUID uuid : displays.keySet().toArray(new UUID[0])) remove(uuid);
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(TextDisplay.class).stream()
                .filter(entity -> entity.getPersistentDataContainer().has(markerKey, PersistentDataType.BYTE))
                .forEach(TextDisplay::remove);
        }
    }
}
