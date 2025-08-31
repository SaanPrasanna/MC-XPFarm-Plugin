package xyz.rgenesis.xPFarm;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.rgenesis.xPFarm.commands.XPFarmCommand;
import xyz.rgenesis.xPFarm.listeners.EntityDamageListener;
import xyz.rgenesis.xPFarm.listeners.MobDeathListener;
import xyz.rgenesis.xPFarm.listeners.PlayerInteractListener;
import xyz.rgenesis.xPFarm.managers.ConfigManager;
import xyz.rgenesis.xPFarm.managers.FarmManager;

public final class XPFarm extends JavaPlugin {
    
    private ConfigManager configManager;
    private FarmManager farmManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        configManager.loadConfig();
        
        this.farmManager = new FarmManager(this);

        getCommand("xpfarm").setExecutor(new XPFarmCommand(this));
        
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new MobDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityDamageListener(this), this);
        
        getLogger().info("XP-Farm plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (farmManager != null) {
            farmManager.cleanup();
        }
        getLogger().info("XP-Farm plugin has been disabled!");
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public FarmManager getFarmManager() {
        return farmManager;
    }
}
