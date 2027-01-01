package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.minestom.server.entity.damage.Damage;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

public interface SlayerBossAbility {
    void onSpawn(SlayerBossMob boss);

    float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount);

    void onDamaged(SlayerBossMob boss, Damage damage, float appliedDamage);

    void onMeleeHit(SlayerBossMob boss, SkyBlockPlayer target);

    void onDeath(SlayerBossMob boss);

    /** Whether hits currently count without damaging the boss, each one as fast as it comes in. */
    default boolean absorbsHits() {
        return false;
    }

    default double ferocityMultiplier() {
        return 1D;
    }

    default double arrowDamageMultiplier(@Nullable SkyBlockItem bow) {
        return 1D;
    }

    default double meleeDamage(double bossDamage) {
        return bossDamage;
    }

    /** Shown on the name tag instead of the boss's health, or null for the health. */
    default @Nullable Text healthTag() {
        return null;
    }

    /** Shown in front of the time left, e.g. {@code Vulnerable (5s) }. */
    default String timerPrefix() {
        return "";
    }

    /** Whether arrows do nothing to the boss. */
    default boolean isImmuneToRanged() {
        return false;
    }

    /** Whether the boss takes no damage from an arrow that would have dealt {@code amount}. */
    default boolean absorbArrow(SlayerBossMob boss, float amount) {
        return false;
    }

    static SlayerBossAbility none() {
        return NoopSlayerBossAbility.INSTANCE;
    }
}
