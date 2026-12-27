package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import net.minestom.server.entity.metadata.animal.tameable.WolfVariant;
import net.minestom.server.registry.RegistryKey;

/** Sven Packmaster's Alpha Chiefs: pups on I to IV, grown wolves on V. Attack intervals are not published. */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
enum WolfBreed {
    WARRIOR("Warrior Wolf", WolfVariant.STRIPED, 20, new double[]{360, 720, 1_440, 1_980, 3_960}),
    RANGER("Ranger Wolf", WolfVariant.RUSTY, 60, new double[]{0, 720, 1_440, 1_980, 3_960}),
    HOWLING("Howling Wolf", WolfVariant.SPOTTED, 100, new double[]{0, 0, 1_230, 1_855, 3_710}),
    EXPLOSIVE("Explosive Wolf", WolfVariant.BLACK, 120, new double[]{0, 0, 0, 3_250, 6_500});

    private final String displayName;
    private final RegistryKey<WolfVariant> variant;
    private final int attackIntervalTicks;
    private final double[] damageByTier;

    double damage(int tier) {
        return damageByTier[tier - 1];
    }

    /** One more breed joins the pack with every tier up to IV. */
    static List<WolfBreed> pack(int tier) {
        return List.of(values()).subList(0, Math.min(tier, values().length));
    }
}
