package xyz.rgenesis.xPFarm.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rgenesis.xPFarm.XPFarm;
import xyz.rgenesis.xPFarm.models.XPFarmData;

import java.util.*;

public class FarmManager {
    private final XPFarm plugin;
    private final Map<UUID, List<XPFarmData>> playerFarms;
    private final Map<Location, XPFarmData> farmLocations;
    private final Map<UUID, Location> playerSelections;
    
    public FarmManager(XPFarm plugin) {
        this.plugin = plugin;
        this.playerFarms = new HashMap<>();
        this.farmLocations = new HashMap<>();
        this.playerSelections = new HashMap<>();
        
        startMobSpawningTask();
    }
    
    public void addPlayerSelection(UUID playerId, Location location) {
        playerSelections.put(playerId, location.clone());
    }
    
    public Location getPlayerSelection(UUID playerId) {
        return playerSelections.get(playerId);
    }
    
    public void removePlayerSelection(UUID playerId) {
        playerSelections.remove(playerId);
    }
    
    public boolean createFarm(UUID playerId, Location location, EntityType mobType) {
        List<XPFarmData> farms = playerFarms.getOrDefault(playerId, new ArrayList<>());
        
        if (farms.size() >= plugin.getConfigManager().getMaxFarmsPerPlayer()) {
            return false;
        }
        
        Location blockLoc = location.getBlock().getLocation();
        if (farmLocations.containsKey(blockLoc)) {
            return false;
        }
        
        XPFarmData farm = new XPFarmData(playerId, blockLoc, mobType);
        farms.add(farm);
        playerFarms.put(playerId, farms);
        farmLocations.put(blockLoc, farm);
        
        removePlayerSelection(playerId);
        
        return true;
    }
    
    public boolean removeFarm(Location location) {
        Location blockLoc = location.getBlock().getLocation();
        XPFarmData farm = farmLocations.get(blockLoc);
        
        if (farm == null) {
            return false;
        }
        
        farm.clearMob();
        
        farmLocations.remove(blockLoc);
        List<XPFarmData> farms = playerFarms.get(farm.getOwner());
        if (farms != null) {
            farms.remove(farm);
            if (farms.isEmpty()) {
                playerFarms.remove(farm.getOwner());
            }
        }
        
        return true;
    }
    
    public XPFarmData getFarmAt(Location location) {
        return farmLocations.get(location.getBlock().getLocation());
    }
    
    public List<XPFarmData> getPlayerFarms(UUID playerId) {
        return playerFarms.getOrDefault(playerId, new ArrayList<>());
    }
    
    public boolean changeFarmMob(Location location, EntityType mobType) {
        XPFarmData farm = getFarmAt(location);
        if (farm == null) {
            return false;
        }
        
        farm.clearMob();
        
        farm.setMobType(mobType);
        
        return true;
    }
    
    private void startMobSpawningTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (XPFarmData farm : farmLocations.values()) {
                    if (farm.isActive() && farm.isChunkLoaded()) {
                        if (hasPlayersNearby(farm.getLocation())) {
                            if (!farm.hasMob()) {
                                spawnMob(farm);
                            }
                        } else {
                            if (farm.hasMob()) {
                                farm.clearMob();
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, plugin.getConfigManager().getMobSpawnDelay());
    }
    
    private boolean hasPlayersNearby(Location location) {
        int chunkX = location.getBlockX() >> 4;
        int chunkZ = location.getBlockZ() >> 4;
        int checkRadius = plugin.getConfigManager().getChunkCheckRadius();
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) {
                int playerChunkX = player.getLocation().getBlockX() >> 4;
                int playerChunkZ = player.getLocation().getBlockZ() >> 4;
                
                int chunkDistance = Math.max(Math.abs(playerChunkX - chunkX), Math.abs(playerChunkZ - chunkZ));
                if (chunkDistance <= checkRadius) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private Player findNearestPlayer(Location location, UUID farmOwner) {
        Player nearestPlayer = null;
        double nearestDistance = Double.MAX_VALUE;
        
        Player owner = Bukkit.getPlayer(farmOwner);
        if (owner != null && owner.getWorld().equals(location.getWorld())) {
            double ownerDistance = owner.getLocation().distance(location);
            if (ownerDistance <= 50) {
                nearestPlayer = owner;
                nearestDistance = ownerDistance;
            }
        }
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) {
                double distance = player.getLocation().distance(location);
                if (distance < nearestDistance && distance <= 50) {
                    nearestPlayer = player;
                    nearestDistance = distance;
                }
            }
        }
        
        return nearestPlayer;
    }
    
    private void spawnMob(XPFarmData farm) {
        Location spawnLoc = farm.getLocation().add(0.5, 1, 0.5);
        
        if (!spawnLoc.getWorld().isChunkLoaded(spawnLoc.getBlockX() >> 4, spawnLoc.getBlockZ() >> 4)) {
            return;
        }
        
        try {
            Entity entity = spawnLoc.getWorld().spawnEntity(spawnLoc, farm.getMobType());
            
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                
                // Set mob properties
                livingEntity.setAI(false);
                livingEntity.setSilent(true);
                livingEntity.setInvulnerable(false); 
                livingEntity.setCustomName("§c[XP Farm] " + farm.getMobType().name());
                livingEntity.setCustomNameVisible(true);
                
                livingEntity.setFireTicks(0);
                livingEntity.setPersistent(true);
                
                try {
                    livingEntity.setVisualFire(false);
                } catch (Exception e) {
                }
                
                try {
                    livingEntity.setGravity(true);
                } catch (Exception e) {
                }
                
                if (livingEntity.getAttribute(Attribute.GENERIC_MAX_HEALTH) != null) {
                    double health = plugin.getConfigManager().getMobHealth();
                    livingEntity.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(health);
                    livingEntity.setHealth(health);
                }
                
                livingEntity.setMetadata("xpfarm", new org.bukkit.metadata.FixedMetadataValue(plugin, farm.getOwner().toString()));
                livingEntity.setMetadata("xpfarm_silent", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
                
                if (plugin.getConfigManager().mobsFacePlayers()) {
                    Player targetPlayer = findNearestPlayer(spawnLoc, farm.getOwner());
                    if (targetPlayer != null) {
                        Location playerLoc = targetPlayer.getEyeLocation();
                        Location mobLoc = livingEntity.getEyeLocation();
                        
                        double dx = playerLoc.getX() - mobLoc.getX();
                        double dz = playerLoc.getZ() - mobLoc.getZ();
                        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                        
                        double dy = playerLoc.getY() - mobLoc.getY();
                        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
                        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontalDistance));
                        
                        pitch = Math.max(-45, Math.min(45, pitch));
                        
                        Location newLoc = livingEntity.getLocation();
                        newLoc.setYaw(yaw);
                        newLoc.setPitch(pitch);
                        livingEntity.teleport(newLoc);
                    }
                }
                
                farm.setCurrentMob(livingEntity);
                
                if (plugin.getConfigManager().showParticles()) {
                    spawnLoc.getWorld().spawnParticle(Particle.PORTAL, spawnLoc, 10);
                }
            }
        } catch (Exception e) {
            if (plugin.getConfigManager().isDebugMode()) {
                plugin.getLogger().warning("Failed to spawn mob at " + spawnLoc + ": " + e.getMessage());
            }
        }
    }
    
    public void onMobDeath(Entity entity, UUID killerId) {
        if (!entity.hasMetadata("xpfarm")) {
            return;
        }
        
        for (XPFarmData farm : farmLocations.values()) {
            if (farm.getCurrentMob() != null && farm.getCurrentMob().equals(entity)) {
                farm.setCurrentMob(null);
                
                if (hasPlayersNearby(farm.getLocation())) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (farm.isActive() && !farm.hasMob() && hasPlayersNearby(farm.getLocation())) {
                            spawnMob(farm);
                        }
                    }, 1L);
                }
                
                break;
            }
        }
    }
    
    public void cleanup() {
        for (XPFarmData farm : farmLocations.values()) {
            farm.clearMob();
        }
        
        playerFarms.clear();
        farmLocations.clear();
        playerSelections.clear();
    }
    
    public int getTotalFarms() {
        return farmLocations.size();
    }
    
    public Set<Location> getAllFarmLocations() {
        return new HashSet<>(farmLocations.keySet());
    }
    
    public int removeAllPlayerFarms(UUID playerId) {
        List<XPFarmData> farms = new ArrayList<>(getPlayerFarms(playerId));
        int removedCount = 0;
        
        for (XPFarmData farm : farms) {
            if (removeFarm(farm.getLocation())) {
                removedCount++;
            }
        }
        
        return removedCount;
    }
    
    public boolean hasFarmAt(Location location) {
        return farmLocations.containsKey(location.getBlock().getLocation());
    }
    
    public int getPlayerFarmCount(UUID playerId) {
        return getPlayerFarms(playerId).size();
    }
}
