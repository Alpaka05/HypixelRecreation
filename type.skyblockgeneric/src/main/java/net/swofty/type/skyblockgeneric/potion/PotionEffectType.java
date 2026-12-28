package net.swofty.type.skyblockgeneric.potion;

import lombok.Getter;
import net.kyori.adventure.util.RGBLike;
import net.minestom.server.color.Color;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.potion.PotionType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.potion.handler.DebuffHandler;
import net.swofty.type.skyblockgeneric.potion.handler.InstantDamageHandler;
import net.swofty.type.skyblockgeneric.potion.handler.InstantHealingHandler;
import net.swofty.type.skyblockgeneric.potion.handler.NoOpHandler;
import net.swofty.type.skyblockgeneric.potion.handler.PotionEffectHandler;
import net.swofty.type.skyblockgeneric.potion.handler.StatBuffHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Getter
public enum PotionEffectType {
    // === BUFF POTIONS ===
    SPEED("Speed", PotionEffectCategory.BUFF, 8, 180, level -> stat(ItemStatistic.SPEED, 5 * level), null),

    STRENGTH("Strength", PotionEffectCategory.BUFF, 8, 180,
            level -> stat(ItemStatistic.STRENGTH, at(level, 5, 12.5, 20, 30, 40, 50, 60, 75)), null),

    CRITICAL("Critical", PotionEffectCategory.BUFF, 4, 180,
            level -> ItemStatistics.builder()
                    .withBase(ItemStatistic.CRITICAL_CHANCE, 5.0 + 5 * level)
                    .withBase(ItemStatistic.CRITICAL_DAMAGE, 10.0 * level)
                    .build(),
            null),

    HASTE("Haste", PotionEffectCategory.BUFF, 4, 180,
            level -> stat(ItemStatistic.MINING_SPEED, 50 * level), PotionEffect.HASTE),

    REGENERATION("Regeneration", PotionEffectCategory.BUFF, 9, 45,
            level -> stat(ItemStatistic.HEALTH_REGENERATION, at(level, 2.5, 5, 7.5, 10, 12.5, 15, 20, 25, 30)), null),

    RESISTANCE("Resistance", PotionEffectCategory.BUFF, 8, 180,
            level -> stat(ItemStatistic.DEFENSE, at(level, 5, 10, 15, 20, 30, 40, 50, 60)), null),

    MANA("Mana", PotionEffectCategory.BUFF, 8, 180, level -> ItemStatistics.empty(), null),

    ABSORPTION("Absorption", PotionEffectCategory.BUFF, 8, 180, level -> ItemStatistics.empty(), null),

    ARCHERY("Archery", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    SPELUNKER("Spelunker", PotionEffectCategory.BUFF, 5, 180,
            level -> stat(ItemStatistic.MINING_FORTUNE, 5 * level), null),

    MAGIC_FIND("Magic Find", PotionEffectCategory.BUFF, 4, 180,
            level -> stat(ItemStatistic.MAGIC_FIND, 2.5 * level), null),

    PET_LUCK("Pet Luck", PotionEffectCategory.BUFF, 4, 180, level -> stat(ItemStatistic.PET_LUCK, 5 * level), null),

    TRUE_RESISTANCE("True Resistance", PotionEffectCategory.BUFF, 4, 180,
            level -> stat(ItemStatistic.TRUE_DEFENSE, 5 * level), null),

    SPIRIT("Spirit", PotionEffectCategory.BUFF, 4, 180,
            level -> ItemStatistics.builder()
                    .withBase(ItemStatistic.SPEED, 10.0 * level)
                    .withBase(ItemStatistic.CRITICAL_DAMAGE, 10.0 * level)
                    .build(),
            null),

    ADRENALINE("Adrenaline", PotionEffectCategory.BUFF, 8, 180, level -> stat(ItemStatistic.SPEED, 5 * level), null),

    AGILITY("Agility", PotionEffectCategory.BUFF, 4, 180, level -> stat(ItemStatistic.SPEED, 10 * level), null),

    DODGE("Dodge", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    EXPERIENCE("Experience", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    BURNING("Burning", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    RABBIT("Rabbit", PotionEffectCategory.BUFF, 6, 180,
            level -> stat(ItemStatistic.SPEED, 10 * level), PotionEffect.JUMP_BOOST),

    KNOCKBACK("Knockback", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    STUN("Stun", PotionEffectCategory.BUFF, 4, 180, level -> ItemStatistics.empty(), null),

    HEALING("Healing", PotionEffectCategory.BUFF, 9, 5, level -> ItemStatistics.empty(), null),

    DUNGEON("Dungeon", PotionEffectCategory.BUFF, 7, 2400, PotionEffectType::dungeonStatistics, null),

    JERRY_CANDY("Jerry Candy", PotionEffectCategory.BUFF, 1, 1200,
            level -> ItemStatistics.builder()
                    .withBase(ItemStatistic.HEALTH, 100.0)
                    .withBase(ItemStatistic.STRENGTH, 20.0)
                    .withBase(ItemStatistic.FEROCITY, 2.0)
                    .withBase(ItemStatistic.INTELLIGENCE, 100.0)
                    .build(),
            null),

    WISPS_ICE_FLAVORED_WATER("Wisp's Ice-Flavored Water", PotionEffectCategory.BUFF, 1, 300,
            level -> ItemStatistics.builder()
                    .withBase(ItemStatistic.HEALTH_REGENERATION, 10.0)
                    .withBase(ItemStatistic.TRUE_DEFENSE, 25.0)
                    .build(),
            null),

    SMOLDERING_POLARIZATION("Smoldering Polarization", PotionEffectCategory.BUFF, 1, 3600,
            level -> ItemStatistics.empty(), null),

    // === INSTANT POTIONS ===
    DAMAGE("Damage", PotionEffectCategory.INSTANT, 8, 0, level -> ItemStatistics.empty(), PotionEffect.INSTANT_DAMAGE),

    STAMINA("Stamina", PotionEffectCategory.INSTANT, 4, 0, level -> ItemStatistics.empty(), null),

    // === DEBUFF POTIONS ===
    POISON("Poison", PotionEffectCategory.DEBUFF, 4, 180, level -> ItemStatistics.empty(), PotionEffect.POISON),

    WEAKNESS("Weakness", PotionEffectCategory.DEBUFF, 8, 180,
            level -> stat(ItemStatistic.DAMAGE, -at(level, 5, 10, 15, 20, 25, 30, 40, 50)), PotionEffect.WEAKNESS),

    SLOWNESS("Slowness", PotionEffectCategory.DEBUFF, 8, 180,
            level -> stat(ItemStatistic.SPEED, -at(level, 20, 40, 75, 99, 150, 240, 380, 500)), PotionEffect.SLOWNESS),

    BLINDNESS("Blindness", PotionEffectCategory.DEBUFF, 3, 3, level -> ItemStatistics.empty(), PotionEffect.BLINDNESS),

    VENOMOUS("Venomous", PotionEffectCategory.DEBUFF, 4, 180, level -> stat(ItemStatistic.SPEED, -5 * level), null),

    WOUNDED("Wounded", PotionEffectCategory.DEBUFF, 4, 180, level -> ItemStatistics.empty(), null),

    // === UTILITY POTIONS ===
    FIRE_RESISTANCE("Fire Resistance", PotionEffectCategory.UTILITY, 1, 180,
            level -> stat(ItemStatistic.HEAT_RESISTANCE, 10), PotionEffect.FIRE_RESISTANCE),

    NIGHT_VISION("Night Vision", PotionEffectCategory.UTILITY, 1, 180,
            level -> ItemStatistics.empty(), PotionEffect.NIGHT_VISION),

    WATER_BREATHING("Water Breathing", PotionEffectCategory.UTILITY, 6, 180,
            level -> stat(ItemStatistic.RESPIRATION, at(level, 15, 30, 45, 60, 80, 100)), PotionEffect.WATER_BREATHING),

    JUMP_BOOST("Jump Boost", PotionEffectCategory.UTILITY, 4, 180,
            level -> ItemStatistics.empty(), PotionEffect.JUMP_BOOST),

    INVISIBILITY("Invisibility", PotionEffectCategory.UTILITY, 1, 180,
            level -> ItemStatistics.empty(), PotionEffect.INVISIBILITY),

    // === WISDOM POTIONS ===
    ALCHEMY_XP_BOOST("Alchemy XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.ALCHEMY_WISDOM, level), null),
    COMBAT_XP_BOOST("Combat XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.COMBAT_WISDOM, level), null),
    ENCHANTING_XP_BOOST("Enchanting XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.ENCHANTING_WISDOM, level), null),
    FARMING_XP_BOOST("Farming XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.FARMING_WISDOM, level), null),
    FISHING_XP_BOOST("Fishing XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.FISHING_WISDOM, level), null),
    FORAGING_XP_BOOST("Foraging XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.FORAGING_WISDOM, level), null),
    MINING_XP_BOOST("Mining XP Boost", PotionEffectCategory.BUFF, 3, 720,
            level -> wisdom(ItemStatistic.MINING_WISDOM, level), null),

    // === SPECIAL POTIONS ===
    COLD_RESISTANCE("Cold Resistance", PotionEffectCategory.BUFF, 4, 180,
            level -> stat(ItemStatistic.COLD_RESISTANCE, 2.5 * level), null),

    HARVEST_HARBINGER("Harvest Harbinger", PotionEffectCategory.BUFF, 5, 1500,
            level -> stat(ItemStatistic.FARMING_FORTUNE, 50), null),

    // === BASE POTIONS ===
    AWKWARD("Awkward", PotionEffectCategory.BASE, 1, 0,
            level -> ItemStatistics.builder().build(),
            null),

    THICK("Thick", PotionEffectCategory.BASE, 1, 0,
            level -> ItemStatistics.builder().build(),
            null),

    MUNDANE("Mundane", PotionEffectCategory.BASE, 1, 0,
            level -> ItemStatistics.builder().build(),
            null),

    WATER("Water", PotionEffectCategory.BASE, 1, 0,
            level -> ItemStatistics.builder().build(),
            null),
    ;

    private final String displayName;
    private final PotionEffectCategory category;
    private final int maxLevel;
    private final int baseSecondsDuration; // Base duration in seconds (before modifiers/alchemy bonus)
    private final Function<Integer, ItemStatistics> statsFunction;
    private final @Nullable PotionEffect minestomEffect; // The vanilla Minestom effect to apply (if any)

    PotionEffectType(String displayName, PotionEffectCategory category, int maxLevel, int baseSecondsDuration,
                     Function<Integer, ItemStatistics> statsFunction, @Nullable PotionEffect minestomEffect) {
        this.displayName = displayName;
        this.category = category;
        this.maxLevel = maxLevel;
        this.baseSecondsDuration = baseSecondsDuration;
        this.statsFunction = statsFunction;
        this.minestomEffect = minestomEffect;
    }

    private static ItemStatistics stat(ItemStatistic statistic, double amount) {
        return ItemStatistics.builder().withBase(statistic, amount).build();
    }

    private static ItemStatistics wisdom(ItemStatistic statistic, int level) {
        return stat(statistic, at(level, 5, 10, 20));
    }

    private static double at(int level, double... values) {
        return values[Math.clamp(level, 1, values.length) - 1];
    }

    /** What a Dungeon Potion of this level is made of. */
    public static List<ActiveEffect> dungeonParts(int level) {
        List<ActiveEffect> parts = new ArrayList<>(List.of(
                new ActiveEffect(REGENERATION, (int) at(level, 1, 2, 3, 3, 3, 4, 4)),
                new ActiveEffect(STRENGTH, (int) at(level, 3, 3, 3, 4, 4, 4, 5)),
                new ActiveEffect(CRITICAL, (int) at(level, 1, 1, 2, 2, 3, 3, 3)),
                new ActiveEffect(SPEED, (int) at(level, 1, 2, 2, 2, 2, 3, 3)),
                new ActiveEffect(RESISTANCE, (int) at(level, 1, 1, 2, 3, 4, 4, 5))));
        if (level >= 4) parts.add(new ActiveEffect(ARCHERY, (int) at(level - 3, 1, 2, 3, 3)));
        return parts;
    }

    private static ItemStatistics dungeonStatistics(int level) {
        return dungeonParts(level).stream().map(ActiveEffect::statistics)
                .reduce(ItemStatistics.empty(), ItemStatistics::add);
    }

    /**
     * Get the ItemStatistics for this potion effect at a given level
     */
    public ItemStatistics getStatistics(int level) {
        if (statsFunction == null) return ItemStatistics.empty();
        return statsFunction.apply(Math.min(level, maxLevel));
    }

    /**
     * Get display name with roman numeral level
     */
    public String getLevelDisplay(int level) {
        if (maxLevel == 1) return displayName;
        return displayName + " " + StringUtility.getAsRomanNumeral(level);
    }

    /**
     * Get the color code for this effect's category
     */
    public String getColor() {
        return category.getColor();
    }

    /**
     * Get the description for this effect at the given level
     */
    public String getDescription(int level) {
        return new ActiveEffect(this, level).description();
    }

    /**
     * Check if this effect has a Minestom (vanilla) visual effect
     */
    public boolean hasMinestomEffect() {
        return minestomEffect != null;
    }

    /** Health per second: Healing lasts five seconds, or as long as the God Potion that includes it. */
    public double getHealingPerSecond(int level) {
        return this == HEALING ? 5.0 * level : 0;
    }

    public double getInstantDamageAmount(int level) {
        return this == DAMAGE ? at(level, 20, 50, 100, 150, 200, 300, 400, 500) : 0;
    }

    public double getPoisonDamagePerSecond(int level) {
        return switch (this) {
            case POISON -> at(level, 10, 20, 40, 60);
            case VENOMOUS -> 5.0 * level;
            default -> 0;
        };
    }

    public double getStaminaHealAmount(int level) {
        return this == STAMINA ? at(level, 150, 215, 315, 515) : 0;
    }

    public double getStaminaManaBoost(int level) {
        return this == STAMINA ? 50.0 * level : 0;
    }

    public double getDodgeChance(int level) {
        return this == DODGE || this == AGILITY ? 10.0 * level : 0;
    }

    public double getStunChance(int level) {
        return this == STUN ? 10.0 * level : 0;
    }

    public double getAbsorption(int level) {
        return this == ABSORPTION || this == ADRENALINE ? at(level, 20, 40, 60, 80, 100, 150, 200, 300) : 0;
    }

    public double getManaPerSecond(int level) {
        return this == MANA ? level : 0;
    }

    public double getBowDamagePercent(int level) {
        return switch (this) {
            case ARCHERY -> at(level, 12.5, 25, 50, 75);
            case DUNGEON -> dungeonParts(level).stream().mapToDouble(ActiveEffect::bowDamagePercent).sum();
            default -> 0;
        };
    }

    public double getHealingReductionPercent(int level) {
        return this == WOUNDED ? 25.0 * level : 0;
    }

    /** Seconds at the given level; the Skill XP boosts and the first Dungeon Potion deviate from the base. */
    public int getBaseDuration(int level) {
        return switch (this) {
            case DUNGEON -> level == 1 ? baseSecondsDuration / 2 : baseSecondsDuration;
            default -> isSkillBoost() ? baseSecondsDuration * Math.min(level, maxLevel) : baseSecondsDuration;
        };
    }

    public boolean isSkillBoost() {
        return switch (this) {
            case ALCHEMY_XP_BOOST, COMBAT_XP_BOOST, ENCHANTING_XP_BOOST, FARMING_XP_BOOST, FISHING_XP_BOOST,
                 FORAGING_XP_BOOST, MINING_XP_BOOST -> true;
            default -> false;
        };
    }

    /** Healing IX, Regeneration IX and Spelunker V only exist in the God Potion. */
    public int getMaxBrewLevel() {
        return switch (this) {
            case HEALING, REGENERATION -> 8;
            case SPELUNKER -> 4;
            default -> maxLevel;
        };
    }

    /** Amplifier of the vanilla effect; Rabbit gains a level of Jump Boost every other level. */
    public byte getVanillaAmplifier(int level) {
        return (byte) (this == RABBIT ? (level - 1) / 2 : level - 1);
    }

    /**
     * Get a PotionEffectType from its name (case-insensitive)
     */
    public static @Nullable PotionEffectType fromName(String name) {
        if (name == null || name.isEmpty()) return null;

        // Handle common aliases from YAML/vanilla naming
        String normalizedName = name.toUpperCase().replace(" ", "_");
        normalizedName = switch (normalizedName) {
            case "INSTANT_HEALTH" -> "HEALING";
            case "INSTANT_DAMAGE", "HARMING" -> "DAMAGE";
            case "JUMP", "LEAPING" -> "JUMP_BOOST";
            case "SWIFTNESS" -> "SPEED";
            default -> normalizedName;
        };

        try {
            return valueOf(normalizedName);
        } catch (IllegalArgumentException e) {
            // Try matching by display name
            for (PotionEffectType type : values()) {
                if (type.displayName.equalsIgnoreCase(name)) {
                    return type;
                }
            }
            return null;
        }
    }

    /**
     * Check if this effect affects mobs when splashed
     */
    public boolean affectsMobs() {
        return switch (this) {
            case HEALING, DAMAGE, POISON, WEAKNESS, SLOWNESS, STUN, VENOMOUS -> true;
            default -> false;
        };
    }

    /**
     * Check if this effect can be applied to other players when splashed
     */
    public boolean affectsOtherPlayers() {
        return getHandler().affectsOtherPlayers();
    }

    /**
     * Get the handler for this effect type.
     * Handlers encapsulate the logic for applying effects.
     */
    public PotionEffectHandler getHandler() {
        return switch (this) {
            // Instant effects
            case HEALING, STAMINA -> new InstantHealingHandler(this);
            case DAMAGE -> new InstantDamageHandler();

            // Debuffs
            case POISON, WEAKNESS, SLOWNESS, BLINDNESS, VENOMOUS, WOUNDED -> new DebuffHandler(this);


            // Base potions (no effect)
            case AWKWARD, THICK, MUNDANE, WATER -> NoOpHandler.INSTANCE;

            // All other buffs
            default -> new StatBuffHandler(this);
        };
    }

    /**
     * Get the vanilla PotionType for this effect, if one exists.
     * Used for setting the potion_contents component on items.
     * @param level The potion level
     * @param isExtended Whether the potion has extended duration
     * @return The vanilla PotionType or null for SkyBlock-only effects
     */
    public @Nullable PotionType getVanillaPotionType(int level, boolean isExtended) {
        return switch (this) {
            case WATER -> PotionType.WATER;
            case AWKWARD -> PotionType.AWKWARD;
            case THICK -> PotionType.THICK;
            case MUNDANE -> PotionType.MUNDANE;
            case SPEED -> isExtended ? PotionType.LONG_SWIFTNESS : (level >= 2 ? PotionType.STRONG_SWIFTNESS : PotionType.SWIFTNESS);
            case STRENGTH -> isExtended ? PotionType.LONG_STRENGTH : (level >= 2 ? PotionType.STRONG_STRENGTH : PotionType.STRENGTH);
            case REGENERATION -> isExtended ? PotionType.LONG_REGENERATION : (level >= 2 ? PotionType.STRONG_REGENERATION : PotionType.REGENERATION);
            case HEALING -> level >= 2 ? PotionType.STRONG_HEALING : PotionType.HEALING;
            case DAMAGE -> level >= 2 ? PotionType.STRONG_HARMING : PotionType.HARMING;
            case POISON -> isExtended ? PotionType.LONG_POISON : (level >= 2 ? PotionType.STRONG_POISON : PotionType.POISON);
            case WEAKNESS -> isExtended ? PotionType.LONG_WEAKNESS : PotionType.WEAKNESS;
            case SLOWNESS -> isExtended ? PotionType.LONG_SLOWNESS : (level >= 2 ? PotionType.STRONG_SLOWNESS : PotionType.SLOWNESS);
            case FIRE_RESISTANCE -> isExtended ? PotionType.LONG_FIRE_RESISTANCE : PotionType.FIRE_RESISTANCE;
            case NIGHT_VISION -> isExtended ? PotionType.LONG_NIGHT_VISION : PotionType.NIGHT_VISION;
            case WATER_BREATHING -> isExtended ? PotionType.LONG_WATER_BREATHING : PotionType.WATER_BREATHING;
            case JUMP_BOOST -> isExtended ? PotionType.LONG_LEAPING : (level >= 2 ? PotionType.STRONG_LEAPING : PotionType.LEAPING);
            case INVISIBILITY -> isExtended ? PotionType.LONG_INVISIBILITY : PotionType.INVISIBILITY;
            default -> null; // SkyBlock-only effects have no vanilla equivalent
        };
    }

    /**
     * Get a custom color for this potion effect.
     * Used when there's no vanilla PotionType or for SkyBlock-specific effects.
     * Colors are based on the effect's theme.
     */
    public RGBLike getPotionColor() {
        return switch (this) {
            // Buff potions - generally positive/bright colors
            case SPEED -> new Color(124, 175, 198); // Light blue (swiftness)
            case STRENGTH -> new Color(147, 36, 35); // Dark red
            case CRITICAL -> new Color(220, 20, 60); // Crimson
            case HASTE -> new Color(217, 192, 67); // Gold/yellow
            case REGENERATION -> new Color(205, 92, 171); // Pink
            case RESISTANCE -> new Color(153, 69, 58); // Brown-red
            case MANA -> new Color(33, 150, 243); // Bright blue
            case ABSORPTION -> new Color(37, 82, 165); // Dark blue
            case ARCHERY -> new Color(255, 127, 80); // Coral/orange
            case SPELUNKER -> new Color(139, 90, 43); // Brown (mining)
            case MAGIC_FIND -> new Color(85, 255, 255); // Cyan
            case PET_LUCK -> new Color(255, 85, 255); // Magenta
            case TRUE_RESISTANCE -> new Color(255, 255, 255); // White
            case SPIRIT -> new Color(170, 170, 255); // Light purple
            case ADRENALINE -> new Color(255, 85, 85); // Light red
            case AGILITY, DODGE -> new Color(144, 238, 144); // Light green
            case EXPERIENCE -> new Color(127, 255, 0); // Chartreuse
            case BURNING -> new Color(255, 100, 0); // Orange-red
            case RABBIT -> new Color(85, 255, 85); // Bright green
            case KNOCKBACK -> new Color(210, 180, 140); // Tan
            case STUN -> new Color(255, 215, 0); // Gold

            // Instant effects
            case HEALING -> new Color(248, 36, 35); // Red (instant health)
            case DAMAGE -> new Color(67, 10, 9); // Dark red (harming)
            case STAMINA -> new Color(255, 128, 0); // Orange
            case DUNGEON -> new Color(248, 36, 35);
            case JERRY_CANDY -> new Color(85, 255, 85);
            case WISPS_ICE_FLAVORED_WATER -> new Color(46, 82, 153);
            case SMOLDERING_POLARIZATION -> new Color(255, 100, 0);

            // Debuffs - darker/muted colors
            case POISON -> new Color(78, 147, 49); // Green
            case WEAKNESS -> new Color(72, 77, 72); // Gray
            case SLOWNESS -> new Color(90, 108, 129); // Slate blue
            case BLINDNESS -> new Color(31, 31, 35); // Near black
            case VENOMOUS -> new Color(50, 100, 50); // Dark green
            case WOUNDED -> new Color(139, 0, 0); // Dark red

            // Utility effects
            case FIRE_RESISTANCE -> new Color(227, 154, 56); // Orange
            case NIGHT_VISION -> new Color(31, 31, 161); // Dark blue
            case WATER_BREATHING -> new Color(46, 82, 153); // Ocean blue
            case JUMP_BOOST -> new Color(34, 255, 76); // Bright green (leaping)
            case INVISIBILITY -> new Color(127, 131, 146); // Gray

            // Wisdom/XP potions
            case ALCHEMY_XP_BOOST, ENCHANTING_XP_BOOST -> new Color(148, 0, 211); // Purple
            case COMBAT_XP_BOOST -> new Color(255, 0, 0); // Red
            case FARMING_XP_BOOST -> new Color(0, 128, 0); // Green
            case FISHING_XP_BOOST -> new Color(0, 191, 255); // Deep sky blue
            case FORAGING_XP_BOOST -> new Color(139, 69, 19); // Saddle brown
            case MINING_XP_BOOST -> new Color(192, 192, 192); // Silver

            // Special potions
            case COLD_RESISTANCE -> new Color(173, 216, 230); // Light blue
            case HARVEST_HARBINGER -> new Color(34, 139, 34); // Forest green

            // Base potions
            case AWKWARD -> new Color(40, 40, 255); // Blue-ish
            case THICK -> new Color(100, 100, 100); // Gray
            case MUNDANE -> new Color(120, 100, 180); // Dull purple
            case WATER -> new Color(55, 93, 198); // Water blue
        };
    }
}
