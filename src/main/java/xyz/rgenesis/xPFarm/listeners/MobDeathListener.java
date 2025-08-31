package xyz.rgenesis.xPFarm.listeners;

import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import xyz.rgenesis.xPFarm.XPFarm;

public class MobDeathListener implements Listener {
    private final XPFarm plugin;
    
    public MobDeathListener(XPFarm plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        
        if (!entity.hasMetadata("xpfarm")) {
            return;
        }
        
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        
        if (!plugin.getConfigManager().mobDropsItems()) {
            event.getDrops().clear(); 
        }
        
        if (plugin.getConfigManager().isCustomXPEnabled()) {
            boolean isBonus = Math.random() < plugin.getConfigManager().getBonusXPChance();
            int customXP = plugin.getConfigManager().calculateCustomXP(entity.getType(), isBonus);
            event.setDroppedExp(customXP);
            
            if (isBonus) {
                killer.sendMessage("§6§l✦ BONUS XP! §e+" + customXP + " XP");
                
                if (plugin.getConfigManager().showParticles()) {
                    killer.getLocation().getWorld().spawnParticle(
                        Particle.VILLAGER_HAPPY, 
                        killer.getLocation().add(0, 1, 0), 
                        15
                    );
                }
            }
        } else {
            event.setDroppedExp(event.getDroppedExp() > 0 ? event.getDroppedExp() : 5);
        }
        
        plugin.getFarmManager().onMobDeath(entity, killer.getUniqueId());
    }
}
