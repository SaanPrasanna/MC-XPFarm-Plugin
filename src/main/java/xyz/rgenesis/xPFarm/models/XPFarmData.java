package xyz.rgenesis.xPFarm.models;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

import java.util.UUID;

public class XPFarmData {
    private final UUID owner;
    private final Location location;
    private EntityType mobType;
    private Entity currentMob;
    private boolean active;
    
    public XPFarmData(UUID owner, Location location, EntityType mobType) {
        this.owner = owner;
        this.location = location.clone();
        this.mobType = mobType;
        this.active = true;
    }
    
    public UUID getOwner() {
        return owner;
    }
    
    public Location getLocation() {
        return location.clone();
    }
    
    public EntityType getMobType() {
        return mobType;
    }
    
    public void setMobType(EntityType mobType) {
        this.mobType = mobType;
    }
    
    public Entity getCurrentMob() {
        return currentMob;
    }
    
    public void setCurrentMob(Entity currentMob) {
        this.currentMob = currentMob;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public boolean hasMob() {
        return currentMob != null && currentMob.isValid();
    }
    
    public void clearMob() {
        if (currentMob != null && currentMob.isValid()) {
            currentMob.remove();
        }
        currentMob = null;
    }
    
    public boolean isChunkLoaded() {
        return location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }
}
