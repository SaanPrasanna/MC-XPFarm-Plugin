package xyz.rgenesis.xPFarm.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import xyz.rgenesis.xPFarm.XPFarm;

public class EntityDeathMessageListener implements Listener {
    private final XPFarm plugin;
    
    public EntityDeathMessageListener(XPFarm plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        
        if (entity.hasMetadata("xpfarm")) {

            // Make the mob silent on
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                livingEntity.setSilent(true);
            }
            
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                livingEntity.setCustomName(null);
                livingEntity.setCustomNameVisible(false);
            }
            
            if (plugin.getConfigManager().isDebugMode()) {
                plugin.getLogger().info("Suppressed death message for XP Farm mob: " + entity.getType().name());
            }
        }
    }
}
