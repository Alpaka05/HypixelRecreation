package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;

public record SlayerDefinition(
    SlayerType type,
    boolean enabled,
    Optional<SlayerUnlockRequirement> unlockRequirement,
    List<MobType> targetMobTypes,
    List<SlayerLevelReward> levels,
    Map<SlayerTier, SlayerTierDefinition> tiers
) {
    public boolean accepts(List<MobType> mobTypes) {
        return mobTypes.stream().anyMatch(targetMobTypes::contains);
    }

    /** Whether killing this mob counts. Wolves share their mob type with every other animal. */
    public boolean accepts(SkyBlockMob mob) {
        return accepts(mob.getMobTypes())
            && (type != SlayerType.SVEN_PACKMASTER || mob.getEntityType() == EntityType.WOLF);
    }

    public int levelForXp(int xp) {
        int level = 0;
        for (SlayerLevelReward reward : levels) {
            if (xp >= reward.requiredXp()) {
                level = reward.level();
            }
        }
        return level;
    }

    /** Total slayer XP needed for {@code level}, or null past the last level. */
    public Integer xpForLevel(int level) {
        for (SlayerLevelReward reward : levels) {
            if (reward.level() == level) {
                return reward.requiredXp();
            }
        }
        return null;
    }
}
