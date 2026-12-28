package net.swofty.type.skyblockgeneric.potion;

import java.util.List;

/** What the God Potion is made of. Its Stun IV has no effect on Hypixel either. */
public final class GodPotion {
    public static final List<ActiveEffect> EFFECTS = List.of(
            new ActiveEffect(PotionEffectType.ABSORPTION, 8, Brew.DR_PAPER),
            new ActiveEffect(PotionEffectType.ADRENALINE, 8),
            new ActiveEffect(PotionEffectType.AGILITY, 4),
            new ActiveEffect(PotionEffectType.ALCHEMY_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.ARCHERY, 4, Brew.TUTTI_FRUTTI_POISON),
            new ActiveEffect(PotionEffectType.BURNING, 4),
            new ActiveEffect(PotionEffectType.COMBAT_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.CRITICAL, 4),
            new ActiveEffect(PotionEffectType.DODGE, 4),
            new ActiveEffect(PotionEffectType.ENCHANTING_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.EXPERIENCE, 4, Brew.VIKING_TEAR),
            new ActiveEffect(PotionEffectType.FARMING_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.FIRE_RESISTANCE, 1),
            new ActiveEffect(PotionEffectType.FISHING_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.FORAGING_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.HASTE, 4),
            new ActiveEffect(PotionEffectType.HEALING, 9),
            new ActiveEffect(PotionEffectType.JERRY_CANDY, 1),
            new ActiveEffect(PotionEffectType.JUMP_BOOST, 4),
            new ActiveEffect(PotionEffectType.MAGIC_FIND, 4),
            new ActiveEffect(PotionEffectType.MANA, 8),
            new ActiveEffect(PotionEffectType.MINING_XP_BOOST, 3),
            new ActiveEffect(PotionEffectType.NIGHT_VISION, 1),
            new ActiveEffect(PotionEffectType.PET_LUCK, 4),
            new ActiveEffect(PotionEffectType.RABBIT, 6),
            new ActiveEffect(PotionEffectType.REGENERATION, 9, Brew.PULPOUS_ORANGE_JUICE),
            new ActiveEffect(PotionEffectType.RESISTANCE, 8, Brew.TEPID_GREEN_TEA),
            new ActiveEffect(PotionEffectType.SPEED, 8, Brew.DECENT_COFFEE),
            new ActiveEffect(PotionEffectType.SPELUNKER, 5),
            new ActiveEffect(PotionEffectType.SPIRIT, 4),
            new ActiveEffect(PotionEffectType.STRENGTH, 8, Brew.KNOCKOFF_COLA),
            new ActiveEffect(PotionEffectType.TRUE_RESISTANCE, 4),
            new ActiveEffect(PotionEffectType.WATER_BREATHING, 6));

    private static final long HOUR_MS = 3_600_000L;
    public static final long MAX_DURATION_MS = 192 * HOUR_MS;

    private GodPotion() {
    }

    /** 12 hours, up to 24 with Alchemy 50. */
    public static long durationMs(int alchemyLevel) {
        return Math.round((12 + 0.24 * Math.min(alchemyLevel, 50)) * HOUR_MS);
    }

    public static boolean contains(PotionEffectType type) {
        return EFFECTS.stream().anyMatch(effect -> effect.type() == type);
    }
}
