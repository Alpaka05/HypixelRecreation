package net.swofty.type.skyblockgeneric.utility;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.tag.Tag;

/** What kind of player hit a {@link Damage} came from, for mobs that react differently to each. */
public enum HitType {
    /** The swing itself. */
    MELEE,
    PROJECTILE,
    /** Damage enchantments and dagger abilities add to a swing. */
    ENCHANTMENT,
    /** Everything else, Ferocity and Venomous among them. */
    OTHER;

    private static final Tag<String> TAG = Tag.String("skyblock_hit_type");

    public Damage mark(Damage damage) {
        damage.setTag(TAG, name());
        return damage;
    }

    public static HitType of(Damage damage) {
        String name = damage.getTag(TAG);
        return name == null ? OTHER : valueOf(name);
    }
}
