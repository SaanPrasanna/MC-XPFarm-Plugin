package xyz.rgenesis.xPFarm.commands;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.rgenesis.xPFarm.XPFarm;
import xyz.rgenesis.xPFarm.models.XPFarmData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class XPFarmCommand implements CommandExecutor, TabCompleter {
    private final XPFarm plugin;
    
    public XPFarmCommand(XPFarm plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        // Check permission first for all commands except help
        if (!player.hasPermission("xpfarm.use")) {
            player.sendMessage("§c§l✖ XP Farm Management - OP Only ✖");
            player.sendMessage("§7Farm creation and management is restricted to operators.");
            player.sendMessage("§7However, all players can kill farm mobs and get XP!");
            player.sendMessage("§7Contact an administrator to create farms for you.");
            return true;
        }
        
        if (args.length == 0) {
            showHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "wand":
                giveWand(player);
                break;
            case "list":
                listFarms(player);
                break;
            case "setmob":
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /xpfarm setmob <mob_type>");
                    return true;
                }
                setMobType(player, args[1]);
                break;
            case "remove":
                if (args.length < 2) {
                    showRemoveHelp(player);
                    return true;
                }
                handleRemoveCommand(player, args);
                break;
            case "xp":
                if (args.length < 2) {
                    showXPHelp(player);
                    return true;
                }
                handleXPCommand(player, args);
                break;
            case "info":
                showInfo(player);
                break;
            case "drops":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                toggleMobDrops(player);
                break;
            case "reload":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                reloadConfig(player);
                break;
            case "debug":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                toggleDebugMode(player);
                break;
            case "facing":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                toggleMobFacing(player);
                break;
            default:
                showHelp(player);
                break;
        }
        
        return true;
    }
    
    private void showHelp(Player player) {
        if (!player.hasPermission("xpfarm.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }
        
        player.sendMessage("§6§l=== XP Farm Management (OP Only) ===");
        player.sendMessage("§7Note: All players can kill farm mobs and get XP!");
        player.sendMessage("§e/xpfarm wand §7- Get the XP Farm wand");
        player.sendMessage("§e/xpfarm list §7- List your farms");
        player.sendMessage("§e/xpfarm setmob <type> §7- Change mob type (while holding wand near farm)");
        player.sendMessage("§e/xpfarm remove all §7- Remove all your farms");
        player.sendMessage("§e/xpfarm xp info §7- Show XP settings and multipliers");
        player.sendMessage("§e/xpfarm info §7- Show plugin information");
        if (player.hasPermission("xpfarm.admin")) {
            player.sendMessage("§e/xpfarm drops §7- Toggle mob item drops");
            player.sendMessage("§e/xpfarm remove <player> §7- Remove all farms of a player");
            player.sendMessage("§e/xpfarm xp set <mob> <amount> §7- Set XP reward for mob type");
            player.sendMessage("§e/xpfarm xp multiplier <value> §7- Set global XP multiplier");
            player.sendMessage("§e/xpfarm xp bonus <chance> <multiplier> §7- Set bonus XP settings");
            player.sendMessage("§e/xpfarm reload §7- Reload configuration");
            player.sendMessage("§e/xpfarm debug §7- Toggle debug mode");
            player.sendMessage("§e/xpfarm facing §7- Toggle mob facing towards players");
        }
        player.sendMessage("§6§l=== Wand Usage ===");
        player.sendMessage("§7Left-click: Select position or remove farm");
        player.sendMessage("§7Right-click: Create farm at selected position");
        player.sendMessage("§7Triple right-click: Remove existing farm");
    }
    
    private void giveWand(Player player) {
        if (!player.hasPermission("xpfarm.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }
        
        Material wandMaterial = plugin.getConfigManager().getWandItem();
        ItemStack wand = new ItemStack(wandMaterial);
        ItemMeta meta = wand.getItemMeta();
        
        meta.setDisplayName("§6§lXP Farm Wand");
        
        List<String> lore = new ArrayList<>();
        lore.add("§7Left-click: Select position or remove farm");
        lore.add("§7Right-click: Create farm at selected position");
        lore.add("§7Triple right-click: Remove farm");
        lore.add("§e§lAvailable Mobs:");
        
        for (String mob : plugin.getConfigManager().getAvailableMobs()) {
            lore.add("§a- " + mob);
        }
        
        meta.setLore(lore);
        wand.setItemMeta(meta);
        player.getInventory().addItem(wand);
        player.sendMessage(plugin.getConfigManager().getMessage("wand-given"));
    }
    
    private void listFarms(Player player) {
        List<XPFarmData> farms = plugin.getFarmManager().getPlayerFarms(player.getUniqueId());
        
        if (farms.isEmpty()) {
            player.sendMessage("§7You don't have any XP farms.");
            return;
        }
        
        player.sendMessage("§6§l=== Your XP Farms ===");
        for (int i = 0; i < farms.size(); i++) {
            XPFarmData farm = farms.get(i);
            String status = farm.isActive() ? "§aActive" : "§cInactive";
            String mobStatus = farm.hasMob() ? "§aMob Present" : "§7No Mob";
            
            player.sendMessage(String.format("§e%d. §7%s §8(%d, %d, %d) §7- %s §8- %s",
                i + 1,
                farm.getMobType().name(),
                farm.getLocation().getBlockX(),
                farm.getLocation().getBlockY(),
                farm.getLocation().getBlockZ(),
                status,
                mobStatus
            ));
        }
        
        int maxFarms = plugin.getConfigManager().getMaxFarmsPerPlayer();
        player.sendMessage(String.format("§7Farms: §e%d§7/§e%d", farms.size(), maxFarms));
    }
    
    private void setMobType(Player player, String mobTypeStr) {
        if (!player.hasPermission("xpfarm.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }
        
        // Check if mob type is valid
        List<String> availableMobs = plugin.getConfigManager().getAvailableMobs();
        if (!availableMobs.contains(mobTypeStr.toUpperCase())) {
            String mobList = String.join(", ", availableMobs);
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-mob", "mobs", mobList));
            return;
        }
        
        try {
            EntityType mobType = EntityType.valueOf(mobTypeStr.toUpperCase());
            
            // Check if player is holding wand
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType() != plugin.getConfigManager().getWandItem() || 
                !item.hasItemMeta() || 
                !item.getItemMeta().hasDisplayName() || 
                !item.getItemMeta().getDisplayName().contains("XP Farm Wand")) {
                player.sendMessage("§cYou must be holding the XP Farm wand!");
                return;
            }
            
            XPFarmData nearbyFarm = null;
            for (XPFarmData farm : plugin.getFarmManager().getPlayerFarms(player.getUniqueId())) {
                if (farm.getLocation().distance(player.getLocation()) <= 5) {
                    nearbyFarm = farm;
                    break;
                }
            }
            
            if (nearbyFarm == null) {
                player.sendMessage("§cNo farm found nearby! Stand within 5 blocks of your farm.");
                return;
            }
            
            // Change mob type
            plugin.getFarmManager().changeFarmMob(nearbyFarm.getLocation(), mobType);
            player.sendMessage("§aFarm mob type changed to: §e" + mobType.name());
            
        } catch (IllegalArgumentException e) {
            String mobList = String.join(", ", availableMobs);
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-mob", "mobs", mobList));
        }
    }
    
    private void showInfo(Player player) {
        player.sendMessage("§6§l=== XP Farm Plugin Info ===");
        player.sendMessage("§7Version: §e1.0");
        player.sendMessage("§7Total Farms: §e" + plugin.getFarmManager().getTotalFarms());
        player.sendMessage("§7Your Farms: §e" + plugin.getFarmManager().getPlayerFarms(player.getUniqueId()).size());
        player.sendMessage("§7Max Farms: §e" + plugin.getConfigManager().getMaxFarmsPerPlayer());
        player.sendMessage("§7Available Mobs: §e" + String.join(", ", plugin.getConfigManager().getAvailableMobs()));
        player.sendMessage("§7Mob Drops: " + (plugin.getConfigManager().mobDropsItems() ? "§aEnabled" : "§cDisabled"));
        player.sendMessage("§7Mobs Face Players: " + (plugin.getConfigManager().mobsFacePlayers() ? "§aEnabled" : "§cDisabled"));
        player.sendMessage("§7Chunk Check Radius: §e" + plugin.getConfigManager().getChunkCheckRadius());
        player.sendMessage("§7Debug Mode: " + (plugin.getConfigManager().isDebugMode() ? "§aEnabled" : "§cDisabled"));
    }
    
    private void toggleMobDrops(Player player) {
        boolean current = plugin.getConfigManager().mobDropsItems();
        plugin.getConfigManager().getConfig().set("mob-drops-items", !current);
        plugin.saveConfig();
        
        String status = !current ? "§aEnabled" : "§cDisabled";
        player.sendMessage("§eMob item drops: " + status);
    }
    
    private void reloadConfig(Player player) {
        plugin.getConfigManager().loadConfig();
        player.sendMessage("§aConfiguration reloaded successfully!");
    }
    
    private void toggleDebugMode(Player player) {
        boolean current = plugin.getConfigManager().isDebugMode();
        plugin.getConfigManager().getConfig().set("debug-mode", !current);
        plugin.saveConfig();
        
        String status = !current ? "§aEnabled" : "§cDisabled";
        player.sendMessage("§eDebug mode: " + status);
    }
    
    private void toggleMobFacing(Player player) {
        boolean current = plugin.getConfigManager().mobsFacePlayers();
        plugin.getConfigManager().getConfig().set("mobs-face-players", !current);
        plugin.saveConfig();
        
        String status = !current ? "§aEnabled" : "§cDisabled";
        player.sendMessage("§eMob facing towards players: " + status);
        player.sendMessage("§7This affects newly spawned mobs only.");
    }
    
    private void showXPHelp(Player player) {
        player.sendMessage("§6§l=== XP Farm XP Commands ===");
        player.sendMessage("§e/xpfarm xp info §7- Show current XP settings");
        if (player.hasPermission("xpfarm.admin")) {
            player.sendMessage("§e/xpfarm xp set <mob> <amount> §7- Set XP reward for mob");
            player.sendMessage("§e/xpfarm xp multiplier <value> §7- Set global XP multiplier");
            player.sendMessage("§e/xpfarm xp bonus <chance> <multiplier> §7- Set bonus XP");
            player.sendMessage("§e/xpfarm xp toggle §7- Toggle custom XP system");
        }
    }
    
    private void handleXPCommand(Player player, String[] args) {
        switch (args[1].toLowerCase()) {
            case "info":
                showXPInfo(player);
                break;
            case "set":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return;
                }
                if (args.length < 4) {
                    player.sendMessage("§cUsage: /xpfarm xp set <mob> <amount>");
                    return;
                }
                setMobXP(player, args[2], args[3]);
                break;
            case "multiplier":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return;
                }
                if (args.length < 3) {
                    player.sendMessage("§cUsage: /xpfarm xp multiplier <value>");
                    return;
                }
                setXPMultiplier(player, args[2]);
                break;
            case "bonus":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return;
                }
                if (args.length < 4) {
                    player.sendMessage("§cUsage: /xpfarm xp bonus <chance> <multiplier>");
                    return;
                }
                setBonusXP(player, args[2], args[3]);
                break;
            case "toggle":
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return;
                }
                toggleXPSystem(player);
                break;
            default:
                showXPHelp(player);
                break;
        }
    }
    
    private void showXPInfo(Player player) {
        player.sendMessage("§6§l=== XP Farm XP Settings ===");
        player.sendMessage("§7Custom XP: " + (plugin.getConfigManager().isCustomXPEnabled() ? "§aEnabled" : "§cDisabled"));
        player.sendMessage("§7Global Multiplier: §e" + plugin.getConfigManager().getGlobalXPMultiplier() + "x");
        player.sendMessage("§7Bonus Chance: §e" + (plugin.getConfigManager().getBonusXPChance() * 100) + "%");
        player.sendMessage("§7Bonus Multiplier: §e" + plugin.getConfigManager().getBonusXPMultiplier() + "x");
        player.sendMessage("§6§l=== Mob XP Rewards ===");
        
        for (String mobType : plugin.getConfigManager().getAvailableMobs()) {
            try {
                EntityType type = EntityType.valueOf(mobType);
                int xp = plugin.getConfigManager().getMobXPReward(type);
                int finalXP = plugin.getConfigManager().calculateFinalXP(type);
                player.sendMessage(String.format("§e%s: §7%d XP §8(final: %d XP)", 
                    mobType, xp, finalXP));
            } catch (IllegalArgumentException e) {
                // Skip invalid mob types
            }
        }
    }
    
    private void setMobXP(Player player, String mobType, String amountStr) {
        try {
            EntityType type = EntityType.valueOf(mobType.toUpperCase());
            int amount = Integer.parseInt(amountStr);
            
            if (amount < 1 || amount > 1000) {
                player.sendMessage("§cXP amount must be between 1 and 1000!");
                return;
            }
            
            plugin.getConfigManager().getConfig().set("xp-settings.mob-xp-rewards." + type.name(), amount);
            plugin.saveConfig();
            
            player.sendMessage("§aSet " + type.name() + " XP reward to " + amount + "!");
            
        } catch (IllegalArgumentException e) {
            player.sendMessage("§cInvalid mob type or XP amount!");
        }
    }
    
    private void setXPMultiplier(Player player, String multiplierStr) {
        try {
            double multiplier = Double.parseDouble(multiplierStr);
            
            if (multiplier < 0.1 || multiplier > 50.0) {
                player.sendMessage("§cMultiplier must be between 0.1 and 50.0!");
                return;
            }
            
            plugin.getConfigManager().getConfig().set("xp-settings.global-xp-multiplier", multiplier);
            plugin.saveConfig();
            
            player.sendMessage("§aSet global XP multiplier to " + multiplier + "x!");
            
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid multiplier value!");
        }
    }
    
    private void setBonusXP(Player player, String chanceStr, String multiplierStr) {
        try {
            double chance = Double.parseDouble(chanceStr);
            double multiplier = Double.parseDouble(multiplierStr);
            
            if (chance < 0.0 || chance > 1.0) {
                player.sendMessage("§cBonus chance must be between 0.0 and 1.0!");
                return;
            }
            
            if (multiplier < 1.0 || multiplier > 10.0) {
                player.sendMessage("§cBonus multiplier must be between 1.0 and 10.0!");
                return;
            }
            
            plugin.getConfigManager().getConfig().set("xp-settings.bonus-xp-chance", chance);
            plugin.getConfigManager().getConfig().set("xp-settings.bonus-xp-multiplier", multiplier);
            plugin.saveConfig();
            
            player.sendMessage("§aSet bonus XP: " + (chance * 100) + "% chance for " + multiplier + "x multiplier!");
            
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid bonus values!");
        }
    }
    
    private void toggleXPSystem(Player player) {
        boolean current = plugin.getConfigManager().isCustomXPEnabled();
        plugin.getConfigManager().getConfig().set("xp-settings.enable-custom-xp", !current);
        plugin.saveConfig();
        
        String status = !current ? "§aEnabled" : "§cDisabled";
        player.sendMessage("§eCustom XP system: " + status);
    }
    
    private void showRemoveHelp(Player player) {
        player.sendMessage("§6§l=== XP Farm Remove Commands ===");
        player.sendMessage("§e/xpfarm remove all §7- Remove all your farms");
        if (player.hasPermission("xpfarm.admin")) {
            player.sendMessage("§e/xpfarm remove <player> §7- Remove all farms of a player");
        }
        player.sendMessage("§7Note: You can also left-click farms with the wand to remove them individually.");
    }
    
    private void handleRemoveCommand(Player player, String[] args) {
        switch (args[1].toLowerCase()) {
            case "all":
                removeAllPlayerFarms(player, player.getUniqueId());
                break;
            default:
                if (!player.hasPermission("xpfarm.admin")) {
                    player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return;
                }
                
                // Try to find player by name
                Player target = plugin.getServer().getPlayer(args[1]);
                if (target != null) {
                    removeAllPlayerFarms(player, target.getUniqueId());
                    player.sendMessage("§aRemoved all farms belonging to " + target.getName());
                } else {
                    player.sendMessage("§cPlayer not found: " + args[1]);
                }
                break;
        }
    }
    
    private void removeAllPlayerFarms(Player executor, UUID targetPlayerId) {
        List<XPFarmData> farms = new ArrayList<>(plugin.getFarmManager().getPlayerFarms(targetPlayerId));
        
        if (farms.isEmpty()) {
            if (executor.getUniqueId().equals(targetPlayerId)) {
                executor.sendMessage("§7You don't have any farms to remove.");
            } else {
                executor.sendMessage("§7That player doesn't have any farms.");
            }
            return;
        }
        
        int removedCount = 0;
        for (XPFarmData farm : farms) {
            if (plugin.getFarmManager().removeFarm(farm.getLocation())) {
                removedCount++;
                
                // Show particles at removed farm location
                if (plugin.getConfigManager().showParticles()) {
                    farm.getLocation().add(0.5, 1, 0.5).getWorld()
                        .spawnParticle(Particle.SMOKE_LARGE, farm.getLocation().add(0.5, 1, 0.5), 5);
                }
            }
        }
        
        if (executor.getUniqueId().equals(targetPlayerId)) {
            executor.sendMessage("§aRemoved §e" + removedCount + "§a farms successfully!");
        } else {
            executor.sendMessage("§aRemoved §e" + removedCount + "§a farms from player!");
        }
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            List<String> subcommands = Arrays.asList("wand", "list", "setmob", "remove", "xp", "info");
            if (sender.hasPermission("xpfarm.admin")) {
                subcommands = new ArrayList<>(subcommands);
                subcommands.add("drops");
                subcommands.add("reload");
                subcommands.add("debug");
                subcommands.add("facing");
            }
            
            for (String subcommand : subcommands) {
                if (subcommand.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(subcommand);
                }
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("setmob")) {
                for (String mob : plugin.getConfigManager().getAvailableMobs()) {
                    if (mob.toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(mob);
                    }
                }
            } else if (args[0].equalsIgnoreCase("remove")) {
                completions.add("all");
                if (sender.hasPermission("xpfarm.admin")) {
                    for (Player player : plugin.getServer().getOnlinePlayers()) {
                        if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                            completions.add(player.getName());
                        }
                    }
                }
            } else if (args[0].equalsIgnoreCase("xp")) {
                List<String> xpCommands = Arrays.asList("info");
                if (sender.hasPermission("xpfarm.admin")) {
                    xpCommands = Arrays.asList("info", "set", "multiplier", "bonus", "toggle");
                }
                
                for (String cmd : xpCommands) {
                    if (cmd.toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(cmd);
                    }
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("xp") && args[1].equalsIgnoreCase("set")) {
            for (String mob : plugin.getConfigManager().getAvailableMobs()) {
                if (mob.toLowerCase().startsWith(args[2].toLowerCase())) {
                    completions.add(mob);
                }
            }
        }
        
        return completions;
    }
}
