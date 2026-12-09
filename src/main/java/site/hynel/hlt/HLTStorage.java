package site.hynel.hlt;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class HLTStorage {
    private final HLTPlugin plugin;
    private final File file;
    private final YamlConfiguration yaml;
    private final Map<UUID, PlayerData> cache = new HashMap<>();

    public HLTStorage(HLTPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.yml");
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        this.yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("players");
        if (root != null) for (String id : root.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(id);
                String path = "players." + id + ".";
                PlayerData d = new PlayerData(uuid,
                    plugin.getConfig().getInt("settings.default-rating", 1000),
                    plugin.getConfig().getString("customization.default-icon", "🗡"),
                    plugin.getConfig().getString("customization.default-color", "#FFFFFF"));
                d.rating = yaml.getInt(path + "rating", d.rating);
                d.kills = yaml.getInt(path + "kills");
                d.deaths = yaml.getInt(path + "deaths");
                d.streak = yaml.getInt(path + "streak");
                d.bestStreak = yaml.getInt(path + "best-streak");
                d.icon = yaml.getString(path + "icon", d.icon);
                d.color = yaml.getString(path + "color", d.color);
                cache.put(uuid, d);
            } catch (IllegalArgumentException ignored) { }
        }
    }

    public int size() { return cache.size(); }

    public PlayerData get(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> new PlayerData(id,
            plugin.getConfig().getInt("settings.default-rating", 1000),
            plugin.getConfig().getString("customization.default-icon", "🗡"),
            plugin.getConfig().getString("customization.default-color", "#FFFFFF")));
    }

    public void save(PlayerData d) {
        String p = "players." + d.uuid + ".";
        yaml.set(p + "rating", d.rating);
        yaml.set(p + "kills", d.kills);
        yaml.set(p + "deaths", d.deaths);
        yaml.set(p + "streak", d.streak);
        yaml.set(p + "best-streak", d.bestStreak);
        yaml.set(p + "icon", d.icon);
        yaml.set(p + "color", d.color);
        saveAll();
    }

    public void saveAll() {
        try { yaml.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Could not save playerdata.yml: " + e.getMessage()); }
    }

    public List<PlayerData> top(int limit) {
        List<PlayerData> result = new ArrayList<>(cache.values());
        result.sort(Comparator.comparingInt((PlayerData d) -> d.rating).reversed());
        return result.subList(0, Math.min(Math.max(0, limit), result.size()));
    }

    public String name(UUID uuid) {
        OfflinePlayer p = Bukkit.getOfflinePlayer(uuid);
        return p.getName() == null ? uuid.toString().substring(0, 8) : p.getName();
    }
}
