package xyz.rgenesis.xPFarm.utils;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;

import java.util.Arrays;
import java.util.List;

public class Utils {
    
    /**
     * Convert color codes in a string
     */
    public static String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
    
    /**
     * Check if a mob type is valid for XP farms
     */
    public static boolean isValidMobType(String mobType, List<String> availableMobs) {
        return availableMobs.contains(mobType.toUpperCase());
    }
    
    /**
     * Get EntityType from string safely
     */
    public static EntityType getEntityType(String mobType) {
        try {
            return EntityType.valueOf(mobType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * Format location for display
     */
    public static String formatLocation(Location location) {
        return String.format("%d, %d, %d", 
            location.getBlockX(), 
            location.getBlockY(), 
            location.getBlockZ());
    }
    
    /**
     * Check if two locations are the same block
     */
    public static boolean isSameBlock(Location loc1, Location loc2) {
        return loc1.getWorld().equals(loc2.getWorld()) &&
               loc1.getBlockX() == loc2.getBlockX() &&
               loc1.getBlockY() == loc2.getBlockY() &&
               loc1.getBlockZ() == loc2.getBlockZ();
    }
    
    /**
     * Get distance between two locations in 2D (ignoring Y)
     */
    public static double getDistance2D(Location loc1, Location loc2) {
        double dx = loc1.getX() - loc2.getX();
        double dz = loc1.getZ() - loc2.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
    
    /**
     * Default mob types supported by the plugin
     */
    public static final List<String> DEFAULT_MOB_TYPES = Arrays.asList(
        "ZOMBIE", "SKELETON", "WITHER_SKELETON", "ENDERMAN"
    );
    
    /**
     * Validate mob type against available types
     */
    public static boolean isValidMobType(EntityType mobType) {
        return mobType != null && Arrays.asList(
            EntityType.ZOMBIE, 
            EntityType.SKELETON, 
            EntityType.WITHER_SKELETON, 
            EntityType.ENDERMAN
        ).contains(mobType);
    }
    
    /**
     * Calculate XP reward based on mob type and multiplier
     */
    public static int calculateXPReward(EntityType mobType, double multiplier) {
        int baseXP = getBaseXPForMob(mobType);
        return (int) Math.max(1, baseXP * multiplier);
    }
    
    /**
     * Get base XP for different mob types
     */
    public static int getBaseXPForMob(EntityType mobType) {
        switch (mobType) {
            case ZOMBIE:
                return 5;
            case SKELETON:
                return 5;
            case WITHER_SKELETON:
                return 5;
            case ENDERMAN:
                return 5;
            default:
                return 5;
        }
    }
    
    /**
     * Validate XP multiplier range
     */
    public static boolean isValidXPMultiplier(double multiplier) {
        return multiplier >= 0.1 && multiplier <= 50.0;
    }
    
    /**
     * Format XP amount for display
     */
    public static String formatXP(int xp) {
        if (xp >= 1000) {
            return String.format("%.1fk", xp / 1000.0);
        }
        return String.valueOf(xp);
    }
}
