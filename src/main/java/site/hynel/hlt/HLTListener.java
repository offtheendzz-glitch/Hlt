package site.hynel.hlt;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HLTListener implements Listener {
    private final HLTPlugin plugin;
    private final Map<String, Long> lastFarm = new HashMap<>();

    public HLTListener(HLTPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer != null && plugin.getConfig().getBoolean("effects.death-lightning.enabled", true)) {
            // Visual-only lightning: no damage and no fire.
            victim.getWorld().strikeLightningEffect(victim.getLocation());
        }
        PlayerData vd = plugin.data().get(victim.getUniqueId());
        vd.deaths++;
        vd.streak = 0;

        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            PlayerData kd = plugin.data().get(killer.getUniqueId());
            kd.kills++;
            kd.streak++;
            playKillSound(killer);
            kd.bestStreak = Math.max(kd.bestStreak, kd.streak);

            long now = System.currentTimeMillis();
            String key = killer.getUniqueId() + ":" + victim.getUniqueId();
            long cooldown = plugin.getConfig().getLong("settings.anti-farm-minutes", 5) * 60_000L;
            Long previous = lastFarm.get(key);
            if (previous == null || now - previous >= cooldown) {
                int gain = plugin.getConfig().getInt("settings.kill-rating-base", 25);
                int loss = plugin.getConfig().getInt("settings.death-rating-loss", 15);
                kd.rating += gain;
                vd.rating = Math.max(0, vd.rating - loss);
                lastFarm.put(key, now);
                killer.sendMessage(HLTPlugin.color(plugin.getConfig().getString("messages.kill", "&a+{rating} HLT")
                    .replace("{rating}", String.valueOf(gain)).replace("{victim}", victim.getName())));
                victim.sendMessage(HLTPlugin.color(plugin.getConfig().getString("messages.death", "&c-{rating} HLT")
                    .replace("{rating}", String.valueOf(loss)).replace("{killer}", killer.getName())));
            } else {
                killer.sendMessage(HLTPlugin.color("&eBạn đã hạ người chơi này gần đây; không nhận thêm HLT."));
            }
            plugin.data().save(kd);
        }
        plugin.data().save(vd);
    }
    private void playKillSound(Player killer) {
        if (!plugin.getConfig().getBoolean("effects.kill-sound.enabled", true)) return;
        playConfiguredSound(killer, "effects.kill-sound.primary", "ENTITY_PLAYER_ATTACK_STRONG",
            "effects.kill-sound.primary-volume", 0.9f,
            "effects.kill-sound.primary-pitch", 0.75f);
        playConfiguredSound(killer, "effects.kill-sound.secondary", "ENTITY_ENDER_DRAGON_GROWL",
            "effects.kill-sound.secondary-volume", 0.35f,
            "effects.kill-sound.secondary-pitch", 1.65f);
    }

    private void playConfiguredSound(Player player, String soundPath, String fallback,
                                     String volumePath, float defaultVolume,
                                     String pitchPath, float defaultPitch) {
        String name = plugin.getConfig().getString(soundPath, fallback);
        try {
            org.bukkit.Sound sound = org.bukkit.Sound.valueOf(name.toUpperCase(java.util.Locale.ROOT));
            float volume = (float) plugin.getConfig().getDouble(volumePath, defaultVolume);
            float pitch = (float) plugin.getConfig().getDouble(pitchPath, defaultPitch);
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Invalid kill sound '" + name + "' at " + soundPath);
        }
    }

}

