package site.endmc.cosmetics.effect;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;

public final class EffectRegistry {
    private final Map<String, CosmeticEffect> effects = new LinkedHashMap<>();
    public void load(JavaPlugin plugin) {
        plugin.saveResource("effects.yml", false);
        effects.clear();
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("unused");
        var y = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new java.io.File(plugin.getDataFolder(), "effects.yml"));
        ConfigurationSection section = y.getConfigurationSection("effects");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            ConfigurationSection c = section.getConfigurationSection(id); if (c == null) continue;
            effects.put(id, new CosmeticEffect(id, c.getString("name", id), c.getString("category", "Special"),
                c.getInt("price", 100), c.getString("icon", "NETHER_STAR"), c.getString("particle", "CRIT"),
                c.getString("sound", "ENTITY_PLAYER_LEVELUP"), c.getString("shape", "BURST"), c.getInt("count", 40),
                c.getDouble("spread", 1.2), c.getInt("duration", 16), c.getString("description", "A unique kill effect.")));
        }
    }
    public Collection<CosmeticEffect> all() { return Collections.unmodifiableCollection(effects.values()); }
    public CosmeticEffect get(String id) { return effects.get(id); }
}
