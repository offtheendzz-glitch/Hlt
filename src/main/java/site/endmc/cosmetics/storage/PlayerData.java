package site.endmc.cosmetics.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.io.IOException;
import java.util.*;

public final class PlayerData {
    private final File file;
    private final YamlConfiguration yaml;
    public PlayerData(JavaPlugin plugin) {
        file = new File(plugin.getDataFolder(), "players.yml");
        if (!file.exists()) try { plugin.getDataFolder().mkdirs(); file.createNewFile(); } catch (IOException e) { plugin.getLogger().severe("Cannot create players.yml: " + e.getMessage()); }
        yaml = YamlConfiguration.loadConfiguration(file);
    }
    private String path(UUID id) { return "players." + id; }
    public Set<String> owned(UUID id) { return new HashSet<>(yaml.getStringList(path(id) + ".owned")); }
    public boolean owns(UUID id, String effect) { return owned(id).contains(effect); }
    public void addOwned(UUID id, String effect) { Set<String> set = owned(id); set.add(effect); yaml.set(path(id) + ".owned", new ArrayList<>(set)); save(); }
    public String equipped(UUID id) { return yaml.getString(path(id) + ".equipped", ""); }
    public void equip(UUID id, String effect) { yaml.set(path(id) + ".equipped", effect); save(); }
    public boolean enabled(UUID id) { return yaml.getBoolean(path(id) + ".enabled", true); }
    public void enabled(UUID id, boolean value) { yaml.set(path(id) + ".enabled", value); save(); }
    private void save() { try { yaml.save(file); } catch (IOException e) { e.printStackTrace(); } }
}
