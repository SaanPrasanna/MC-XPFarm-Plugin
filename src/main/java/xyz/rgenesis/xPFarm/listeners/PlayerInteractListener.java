package xyz.rgenesis.xPFarm.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rgenesis.xPFarm.XPFarm;
import xyz.rgenesis.xPFarm.models.XPFarmData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerInteractListener implements Listener {
    private final XPFarm plugin;
    private final Map<UUID, ClickData> playerClicks;
    
    public PlayerInteractListener(XPFarm plugin) {
        this.plugin = plugin;
        this.playerClicks = new HashMap<>();
    }
    
    private static class ClickData {
        int clickCount;
        long lastClickTime;
        Block lastClickedBlock;
        
        ClickData() {
            this.clickCount = 0;
            this.lastClickTime = 0;
            this.lastClickedBlock = null;
        }
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        
        if (item == null || item.getType() != plugin.getConfigManager().getWandItem()) {
            return;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName() || !meta.getDisplayName().contains("XP Farm Wand")) {
            return;
        }
        
        if (!player.hasPermission("xpfarm.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            event.setCancelled(true);
            return;
        }
        
        event.setCancelled(true);
        
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            handleLeftClick(player, event.getClickedBlock());
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            handleRightClick(player, event.getClickedBlock());
        }
    }
    
    private void handleLeftClick(Player player, Block block) {
        if (block == null) {
            return;
        }
        
        XPFarmData existingFarm = plugin.getFarmManager().getFarmAt(block.getLocation());
        if (existingFarm != null) {
            if (existingFarm.getOwner().equals(player.getUniqueId())) {
                boolean removed = plugin.getFarmManager().removeFarm(block.getLocation());
                if (removed) {
                    player.sendMessage(plugin.getConfigManager().getMessage("farm-removed"));
                    player.sendMessage("§7Farm removed! You now have §e" + 
                        plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size() + "§7/§e" + 
                        plugin.getConfigManager().getMaxFarmsPerPlayer() + "§7 farms.");
                    
                    if (plugin.getConfigManager().showParticles()) {
                        Location particleLoc = block.getLocation().clone().add(0.5, 1, 0.5);
                        particleLoc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 10);
                    }
                } else {
                    player.sendMessage("§cFailed to remove farm!");
                }
            } else {
                player.sendMessage("§cThis farm belongs to another player! You can only remove your own farms.");
            }
            return;
        }
        
        plugin.getFarmManager().addPlayerSelection(player.getUniqueId(), block.getLocation());
        player.sendMessage(plugin.getConfigManager().getMessage("position-selected"));
        
        int currentFarms = plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size();
        int maxFarms = plugin.getConfigManager().getMaxFarmsPerPlayer();
        player.sendMessage("§7Current farms: §e" + currentFarms + "§7/§e" + maxFarms);
        
        if (plugin.getConfigManager().showParticles()) {
            Location particleLoc = block.getLocation().clone().add(0.5, 1, 0.5);
            particleLoc.getWorld().spawnParticle(Particle.VILLAGER_HAPPY, particleLoc, 5);
        }
    }
    
    private void handleRightClick(Player player, Block block) {
        if (block == null) {
            return;
        }
        
        if (handleTripleClick(player, block)) {
            return;
        }
        
        Location selectedLoc = plugin.getFarmManager().getPlayerSelection(player.getUniqueId());
        if (selectedLoc == null) {
            player.sendMessage("§cPlease left-click a block first to select a position!");
            return;
        }
        
        int currentFarms = plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size();
        int maxFarms = plugin.getConfigManager().getMaxFarmsPerPlayer();
        
        if (currentFarms >= maxFarms) {
            player.sendMessage(plugin.getConfigManager().getMessage("max-farms-reached", "max", String.valueOf(maxFarms)));
            return;
        }
        
        boolean success = plugin.getFarmManager().createFarm(
            player.getUniqueId(), 
            selectedLoc,
            plugin.getConfigManager().getDefaultMob()
        );
        
        if (success) {
            String mobName = plugin.getConfigManager().getDefaultMob().name();
            player.sendMessage(plugin.getConfigManager().getMessage("farm-created", "mob", mobName));
            
            int newCount = plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size();
            player.sendMessage("§7You now have §e" + newCount + "§7/§e" + maxFarms + "§7 farms.");
            
            if (plugin.getConfigManager().showParticles()) {
                Location particleLoc = selectedLoc.clone().add(0.5, 1, 0.5);
                particleLoc.getWorld().spawnParticle(Particle.HEART, particleLoc, 10);
            }
        } else {
            player.sendMessage("§cFailed to create farm! Location may already be occupied.");
        }
    }
    
    private boolean handleTripleClick(Player player, Block block) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        
        ClickData clickData = playerClicks.computeIfAbsent(playerId, k -> new ClickData());
        
        if (clickData.lastClickedBlock != null && 
            clickData.lastClickedBlock.equals(block) && 
            (currentTime - clickData.lastClickTime) < 1000) {
            
            clickData.clickCount++;
            clickData.lastClickTime = currentTime;
            
            if (clickData.clickCount >= 3) {
                XPFarmData existingFarm = plugin.getFarmManager().getFarmAt(block.getLocation());
                if (existingFarm != null) {
                    if (existingFarm.getOwner().equals(player.getUniqueId())) {
                        boolean removed = plugin.getFarmManager().removeFarm(block.getLocation());
                        if (removed) {
                            player.sendMessage("§c§lTriple-click detected! §aFarm removed!");
                            player.sendMessage("§7You now have §e" + 
                                plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size() + "§7/§e" + 
                                plugin.getConfigManager().getMaxFarmsPerPlayer() + "§7 farms.");
                            
                            if (plugin.getConfigManager().showParticles()) {
                                Location particleLoc = block.getLocation().clone().add(0.5, 1, 0.5);
                                particleLoc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 15);
                            }
                        } else {
                            player.sendMessage("§cFailed to remove farm!");
                        }
                    } else {
                        player.sendMessage("§cThis farm belongs to another player! You can only remove your own farms.");
                    }
                } else {
                    player.sendMessage("§cNo farm found at this location!");
                }
                
                clickData.clickCount = 0;
                clickData.lastClickedBlock = null;
                return true;
            }
        } else {
            clickData.clickCount = 1;
            clickData.lastClickTime = currentTime;
            clickData.lastClickedBlock = block;
        }
        
        new BukkitRunnable() {
            @Override
            public void run() {
                ClickData data = playerClicks.get(playerId);
                if (data != null && (System.currentTimeMillis() - data.lastClickTime) >= 1000) {
                    data.clickCount = 0;
                    data.lastClickedBlock = null;
                }
            }
        }.runTaskLater(plugin, 25L); // 1.25 seconds delay
        
        return false; // Not a triple click
    }
}
