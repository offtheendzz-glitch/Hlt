package site.endmc.cosmetics.effect;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.util.concurrent.atomic.AtomicInteger;

public final class EffectEngine {
    private final JavaPlugin plugin;
    private final AtomicInteger active = new AtomicInteger();
    public EffectEngine(JavaPlugin plugin) { this.plugin = plugin; }
    public void play(Location origin, CosmeticEffect effect) {
        int cap = plugin.getConfig().getInt("settings.max-active-effects", 4);
        if (active.get() >= cap) return;
        active.incrementAndGet();
        new BukkitRunnable() {
            int tick = 0;
            final int duration = Math.max(4, Math.min(effect.duration(), 50));
            @Override public void run() {
                if (tick++ >= duration || origin.getWorld() == null) { active.decrementAndGet(); cancel(); return; }
                draw(origin.clone(), effect, tick, duration);
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
    private void draw(Location base, CosmeticEffect e, int tick, int duration) {
        World w = base.getWorld(); if (w == null) return;
        Particle p;
        try { p = Particle.valueOf(e.particle().toUpperCase()); } catch (IllegalArgumentException ex) { p = Particle.CRIT; }
        int budget = Math.max(1, plugin.getConfig().getInt("settings.particle-budget-per-effect", 90));
        int n = Math.max(1, Math.min(Math.min(e.count(), budget), 90));
        double phase = tick * 0.42, radius = Math.max(.3, e.spread());
        String shape = e.shape().toUpperCase();
        switch (shape) {
            case "RING" -> { for (int i=0;i<n;i++) { double a=2*Math.PI*i/n; spawn(w,p,base.clone().add(Math.cos(a)*radius, .15+Math.sin(tick*.25)*.2, Math.sin(a)*radius)); } }
            case "SPIRAL" -> { for (int i=0;i<Math.min(n,28);i++) { double a=phase+i*.38; spawn(w,p,base.clone().add(Math.cos(a)*radius, (double)i/28*2.2, Math.sin(a)*radius)); } }
            case "COLUMN" -> { for (int i=0;i<Math.min(n,24);i++) spawn(w,p,base.clone().add(Math.sin(phase+i)*radius*.45, i*.09, Math.cos(phase+i)*radius*.45)); }
            case "WAVE" -> { for (int i=0;i<Math.min(n,24);i++) { double a=2*Math.PI*i/24; spawn(w,p,base.clone().add(Math.cos(a)*(radius+tick*.06), .1, Math.sin(a)*(radius+tick*.06))); } }
            case "FOUNTAIN" -> { for (int i=0;i<Math.min(n,18);i++) spawn(w,p,base.clone().add(Math.sin(i*2.4+phase)*.35, Math.max(.1, Math.sin(tick*.22+i*.1))*1.8, Math.cos(i*2.4+phase)*.35)); }
            case "SNOWBURST" -> snowBurst(base, tick, duration, n);
            case "CROSS" -> { for(int i=0;i<Math.min(n,20);i++){ double v=(i-10)*.13; spawn(w,p,base.clone().add(v,.2,0)); spawn(w,p,base.clone().add(0,.2,v)); } }
            case "HEART" -> { for(int i=0;i<Math.min(n,24);i++){ double a=2*Math.PI*i/24; double x=16*Math.pow(Math.sin(a),3)/16; double z=(13*Math.cos(a)-5*Math.cos(2*a)-2*Math.cos(3*a)-Math.cos(4*a))/16; spawn(w,p,base.clone().add(x*radius, .8+z*radius, 0)); } }
            default -> { w.spawnParticle(p, base.clone().add(0,.7,0), n, radius*.45, .65, radius*.45, .02); }
        }
        if (tick == 1) playSound(w, base, e.sound());
    }
    private void spawn(World w, Particle p, Location l) { w.spawnParticle(p,l,1,0,0,0,0); }
    private void playSound(World w, Location l, String key) { try { w.playSound(l, Sound.valueOf(key.toUpperCase()), .8f, 1f); } catch (IllegalArgumentException ignored) { w.playSound(l, Sound.ENTITY_PLAYER_LEVELUP, .8f, 1f); } }
    private void snowBurst(Location start, int tick, int duration, int count) {
        World w=start.getWorld(); if(w==null)return;
        ItemStack snow=new ItemStack(Material.SNOWBALL);
        int particles=Math.min(24,Math.max(8,count/2));
        for(int i=0;i<particles;i++){
            double a=2*Math.PI*i/particles, speed=.10+((i%4)*.035);
            double x=Math.cos(a)*speed*tick, z=Math.sin(a)*speed*tick;
            double y=Math.max(.04, .48*tick-.035*tick*tick);
            Location point=start.clone().add(x,y,z);
            if(point.getY() > w.getHighestBlockYAt(point)+.05 && tick<duration)
                w.spawnParticle(Particle.ITEM,point,1,.015,.015,.015,0,snow);
        }
    }
}
