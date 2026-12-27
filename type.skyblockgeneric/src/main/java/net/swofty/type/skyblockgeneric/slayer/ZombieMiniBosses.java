package net.swofty.type.skyblockgeneric.slayer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import org.jetbrains.annotations.Nullable;

/** Which mini-boss a kill during a Revenant Horror quest brings: 20 % per kill, and from tier IV on 20 % of those are the stronger one. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ZombieMiniBosses {
    private static final double SPAWN_CHANCE = 0.20D;
    private static final double STRONGER_CHANCE = 0.20D;
    private static final double MINIMUM_PROGRESS = 0.19D;
    private static final long COOLDOWN_MS = 1_000L;

    public static SlayerMiniBossMob.@Nullable Kind roll(SlayerTier tier, double questProgress, long msSinceLast,
                                                        double spawnRoll, double strongerRoll) {
        if (questProgress < MINIMUM_PROGRESS || msSinceLast < COOLDOWN_MS || spawnRoll >= SPAWN_CHANCE) {
            return null;
        }
        boolean stronger = strongerRoll < STRONGER_CHANCE;
        return switch (tier) {
            case I, II -> null;
            case III -> SlayerMiniBossMob.Kind.REVENANT_SYCOPHANT;
            case IV -> stronger ? SlayerMiniBossMob.Kind.DEFORMED_REVENANT : SlayerMiniBossMob.Kind.REVENANT_CHAMPION;
            case V -> stronger ? SlayerMiniBossMob.Kind.ATONED_REVENANT : SlayerMiniBossMob.Kind.ATONED_CHAMPION;
        };
    }
}
