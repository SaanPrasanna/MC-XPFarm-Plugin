# XP Farm Plugin - XP Configuration Examples

## Basic XP Configuration

### Default XP Settings
```yaml
xp-settings:
  enable-custom-xp: true
  global-xp-multiplier: 1.0
  mob-xp-rewards:
    ZOMBIE: 5
    SKELETON: 5
    WITHER_SKELETON: 7
    ENDERMAN: 8
  bonus-xp-chance: 0.1
  bonus-xp-multiplier: 2.0
```

## Advanced XP Configurations

### High XP Server Configuration
```yaml
xp-settings:
  enable-custom-xp: true
  global-xp-multiplier: 3.0         # 3x XP multiplier
  mob-xp-rewards:
    ZOMBIE: 10
    SKELETON: 12
    WITHER_SKELETON: 15
    ENDERMAN: 20
  bonus-xp-chance: 0.25             # 25% bonus chance
  bonus-xp-multiplier: 3.0          # 3x bonus multiplier
```

### Balanced PvP Server Configuration
```yaml
xp-settings:
  enable-custom-xp: true
  global-xp-multiplier: 0.5         # Reduced XP for balance
  mob-xp-rewards:
    ZOMBIE: 3
    SKELETON: 3
    WITHER_SKELETON: 4
    ENDERMAN: 5
  bonus-xp-chance: 0.05             # 5% bonus chance
  bonus-xp-multiplier: 1.5          # 1.5x bonus multiplier
```

### Economy Server Configuration
```yaml
xp-settings:
  enable-custom-xp: true
  global-xp-multiplier: 2.0
  mob-xp-rewards:
    ZOMBIE: 8
    SKELETON: 10
    WITHER_SKELETON: 12
    ENDERMAN: 15
  bonus-xp-chance: 0.15             # 15% bonus chance
  bonus-xp-multiplier: 2.5          # 2.5x bonus multiplier
```

## Command Examples

### Setting Individual Mob XP
```
/xpfarm xp set ZOMBIE 10          # Set Zombie XP to 10
/xpfarm xp set ENDERMAN 25        # Set Enderman XP to 25
/xpfarm xp set WITHER_SKELETON 15 # Set Wither Skeleton XP to 15
```

### Adjusting Global Multiplier
```
/xpfarm xp multiplier 2.0         # Double all XP rewards
/xpfarm xp multiplier 0.5         # Halve all XP rewards
/xpfarm xp multiplier 1.5         # 1.5x XP multiplier
```

### Configuring Bonus System
```
/xpfarm xp bonus 0.2 3.0          # 20% chance for 3x bonus
/xpfarm xp bonus 0.1 2.0          # 10% chance for 2x bonus
/xpfarm xp bonus 0.05 5.0         # 5% chance for 5x bonus
```

### Toggle XP System
```
/xpfarm xp toggle                  # Enable/disable custom XP
/xpfarm xp info                    # View current XP settings
```

## XP Calculation Examples

### Base Calculation
- Mob Base XP: 5
- Global Multiplier: 2.0
- **Result: 10 XP**

### With Bonus (if triggered)
- Mob Base XP: 5
- Global Multiplier: 2.0
- Bonus Multiplier: 3.0
- **Result: 30 XP** (with bonus message and particles)

### Different Mob Types
```
ZOMBIE (Base: 5) × Global (2.0) = 10 XP
SKELETON (Base: 5) × Global (2.0) = 10 XP  
WITHER_SKELETON (Base: 7) × Global (2.0) = 14 XP
ENDERMAN (Base: 8) × Global (2.0) = 16 XP
```

## Tips for Server Administrators

### Performance Considerations
- Higher bonus chances may cause more particle effects
- Very high XP values may affect server balance
- Monitor player progression rates

### Balancing Guidelines
- **Casual Servers**: 1.5-3.0x global multiplier
- **Competitive Servers**: 0.5-1.0x global multiplier  
- **Economy Servers**: 2.0-5.0x global multiplier
- **Bonus Chance**: Usually 5-25% works best
- **Bonus Multiplier**: 1.5-3.0x prevents being overpowered

### Testing Configuration
1. Set up test farms with different mob types
2. Test XP rates with different player levels
3. Monitor server performance with multiple active farms
4. Adjust based on player feedback

### Common Issues and Solutions

**Players getting too much XP:**
- Lower global multiplier
- Reduce bonus chance/multiplier
- Decrease individual mob XP values

**Players getting too little XP:**
- Increase global multiplier
- Increase bonus chance
- Raise individual mob XP values

**Lag from particle effects:**
- Reduce bonus chance
- Disable particles: `show-particles: false`
- Limit number of farms per player
