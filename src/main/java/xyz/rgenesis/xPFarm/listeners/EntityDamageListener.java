package xyz.rgenesis.xPFarm.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import xyz.rgenesis.xPFarm.XPFarm;

public class EntityDamageListener implements Listener {
    private final XPFarm plugin;
    
    public EntityDamageListener(XPFarm plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        
        if (!entity.hasMetadata("xpfarm")) {
            return;
        }
        
        // Allow player damage but prevent environmental damage
        if (event instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent entityEvent = (EntityDamageByEntityEvent) event;
            if (entityEvent.getDamager() instanceof Player) {
                return;
            }
        }
        
        EntityDamageEvent.DamageCause cause = event.getCause();
        switch (cause) {
            case FIRE:
            case FIRE_TICK:
            case LAVA:
            case SUFFOCATION:
            case DROWNING:
            case FALL:
            case VOID:
            case LIGHTNING:
            case FREEZE:
            case HOT_FLOOR:
                event.setCancelled(true);
                
                if (cause == EntityDamageEvent.DamageCause.FIRE || cause == EntityDamageEvent.DamageCause.FIRE_TICK) {
                    entity.setFireTicks(0);
                }
                break;
            default:
                break;
        }
    }
}
