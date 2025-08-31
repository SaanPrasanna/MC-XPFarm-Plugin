package xyz.rgenesis.xPFarm.managers;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import xyz.rgenesis.xPFarm.XPFarm;

import java.util.Arrays;
import java.util.List;

public class ConfigManager {
    private final XPFarm plugin;
    private FileConfiguration config;
    
    public ConfigManager(XPFarm plugin) {
        this.plugin = plugin;
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        
        setDefaults();
        plugin.saveConfig();
    }
    
    private void setDefaults() {
        if (!config.contains("wand-item")) {
            config.set("wand-item", "STICK");
        }
        
        if (!config.contains("selection-particle")) {
            config.set("selection-particle", "VILLAGER_HAPPY");
        }
        
        if (!config.contains("max-farms-per-player")) {
            config.set("max-farms-per-player", 3);
        }
        
        if (!config.contains("mob-spawn-delay")) {
            config.set("mob-spawn-delay", 20);
        }
        
        if (!config.contains("available-mobs")) {
            config.set("available-mobs", Arrays.asList("ZOMBIE", "SKELETON", "WITHER_SKELETON", "ENDERMAN"));
        }
        
        if (!config.contains("default-mob")) {
            config.set("default-mob", "ZOMBIE");
        }
        
        if (!config.contains("mob-health")) {
            config.set("mob-health", 1.0);
        }
        
        if (!config.contains("show-particles")) {
            config.set("show-particles", true);
        }
        
        if (!config.contains("mobs-face-players")) {
            config.set("mobs-face-players", true);
        }
        
        if (!config.contains("mob-drops-items")) {
            config.set("mob-drops-items", false);
        }
        
        if (!config.contains("chunk-check-radius")) {
            config.set("chunk-check-radius", 2);
        }
        
        if (!config.contains("debug-mode")) {
            config.set("debug-mode", false);
        }
        
        // XP Configuration
        if (!config.contains("xp-settings.enable-custom-xp")) {
            config.set("xp-settings.enable-custom-xp", true);
        }
        
        if (!config.contains("xp-settings.global-xp-multiplier")) {
            config.set("xp-settings.global-xp-multiplier", 1.0);
        }
        
        if (!config.contains("xp-settings.mob-xp-rewards.ZOMBIE")) {
            config.set("xp-settings.mob-xp-rewards.ZOMBIE", 5);
        }
        
        if (!config.contains("xp-settings.mob-xp-rewards.SKELETON")) {
            config.set("xp-settings.mob-xp-rewards.SKELETON", 5);
        }
        
        if (!config.contains("xp-settings.mob-xp-rewards.WITHER_SKELETON")) {
            config.set("xp-settings.mob-xp-rewards.WITHER_SKELETON", 7);
        }
        
        if (!config.contains("xp-settings.mob-xp-rewards.ENDERMAN")) {
            config.set("xp-settings.mob-xp-rewards.ENDERMAN", 8);
        }
        
        if (!config.contains("xp-settings.bonus-xp-chance")) {
            config.set("xp-settings.bonus-xp-chance", 0.1); // 10% chance
        }
        
        if (!config.contains("xp-settings.bonus-xp-multiplier")) {
            config.set("xp-settings.bonus-xp-multiplier", 2.0);
        }
        
        if (!config.contains("messages.wand-given")) {
            config.set("messages.wand-given", "&aYou have been given the XP Farm wand!");
        }
        
        if (!config.contains("messages.position-selected")) {
            config.set("messages.position-selected", "&aPosition selected! Right-click to confirm the farm location.");
        }
        
        if (!config.contains("messages.farm-created")) {
            config.set("messages.farm-created", "&aXP Farm created successfully! Mob type: &e{mob}");
        }
        
        if (!config.contains("messages.farm-removed")) {
            config.set("messages.farm-removed", "&cXP Farm removed!");
        }
        
        if (!config.contains("messages.max-farms-reached")) {
            config.set("messages.max-farms-reached", "&cYou have reached the maximum number of farms ({max})!");
        }
        
        if (!config.contains("messages.no-permission")) {
            config.set("messages.no-permission", "&cYou don't have permission to use this command!");
        }
        
        if (!config.contains("messages.invalid-mob")) {
            config.set("messages.invalid-mob", "&cInvalid mob type! Available: {mobs}");
        }
    }
    
    public Material getWandItem() {
        if (config == null) {
            return Material.STICK;
        }
        try {
            return Material.valueOf(config.getString("wand-item", "STICK"));
        } catch (IllegalArgumentException e) {
            return Material.STICK;
        }
    }
    
    public int getMaxFarmsPerPlayer() {
        if (config == null) {
            return 3;
        }
        return config.getInt("max-farms-per-player", 3);
    }
    
    public int getMobSpawnDelay() {
        if (config == null) {
            return 20;
        }
        return config.getInt("mob-spawn-delay", 20);
    }
    
    public List<String> getAvailableMobs() {
        if (config == null) {
            return Arrays.asList("ZOMBIE", "SKELETON", "WITHER_SKELETON", "ENDERMAN");
        }
        return config.getStringList("available-mobs");
    }
    
    public EntityType getDefaultMob() {
        if (config == null) {
            return EntityType.ZOMBIE;
        }
        try {
            return EntityType.valueOf(config.getString("default-mob", "ZOMBIE"));
        } catch (IllegalArgumentException e) {
            return EntityType.ZOMBIE;
        }
    }
    
    public double getMobHealth() {
        if (config == null) {
            return 1.0;
        }
        return config.getDouble("mob-health", 1.0);
    }
    
    public boolean showParticles() {
        if (config == null) {
            return true;
        }
        return config.getBoolean("show-particles", true);
    }
    
    public boolean mobsFacePlayers() {
        if (config == null) {
            return true;
        }
        return config.getBoolean("mobs-face-players", true);
    }
    
    public boolean mobDropsItems() {
        if (config == null) {
            return false;
        }
        return config.getBoolean("mob-drops-items", false);
    }
    
    public int getChunkCheckRadius() {
        if (config == null) {
            return 2;
        }
        return config.getInt("chunk-check-radius", 2);
    }
    
    public boolean isDebugMode() {
        if (config == null) {
            return false;
        }
        return config.getBoolean("debug-mode", false);
    }
    
    public String getMessage(String path) {
        if (config == null) {
            return "Configuration not loaded: " + path;
        }
        return config.getString("messages." + path, "Message not found: " + path)
                .replace("&", "§");
    }
    
    public String getMessage(String path, String placeholder, String value) {
        return getMessage(path).replace("{" + placeholder + "}", value);
    }
    
    public FileConfiguration getConfig() {
        return config;
    }
    
    // XP Configuration Methods
    public boolean isCustomXPEnabled() {
        if (config == null) {
            return true;
        }
        return config.getBoolean("xp-settings.enable-custom-xp", true);
    }
    
    public double getGlobalXPMultiplier() {
        if (config == null) {
            return 1.0;
        }
        return config.getDouble("xp-settings.global-xp-multiplier", 1.0);
    }
    
    public int getMobXPReward(EntityType mobType) {
        if (config == null) {
            return 5;
        }
        String path = "xp-settings.mob-xp-rewards." + mobType.name();
        return config.getInt(path, 5);
    }
    
    public double getBonusXPChance() {
        if (config == null) {
            return 0.1;
        }
        return config.getDouble("xp-settings.bonus-xp-chance", 0.1);
    }
    
    public double getBonusXPMultiplier() {
        if (config == null) {
            return 2.0;
        }
        return config.getDouble("xp-settings.bonus-xp-multiplier", 2.0);
    }
    
    public int calculateFinalXP(EntityType mobType) {
        int baseXP = getMobXPReward(mobType);
        double multiplier = getGlobalXPMultiplier();
        
        if (Math.random() < getBonusXPChance()) {
            multiplier *= getBonusXPMultiplier();
        }
        
        return Math.max(1, (int) (baseXP * multiplier));
    }
    
    public int calculateCustomXP(EntityType mobType, boolean isBonus) {
        int baseXP = getMobXPReward(mobType);
        double multiplier = getGlobalXPMultiplier();
        
        if (isBonus) {
            multiplier *= getBonusXPMultiplier();
        }
        
        return Math.max(1, (int) (baseXP * multiplier));
    }
}
