package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;

public record SlayerDefinition(
    SlayerType type,
    boolean enabled,
    Optional<SlayerUnlockRequirement> unlockRequirement,
    List<MobType> bossMobTypes,
    List<MobType> targetMobTypes,
    Set<EntityType> targetEntityTypes,
    List<SlayerLevelReward> levels,
    Map<SlayerTier, SlayerTierDefinition> tiers,
    List<SlayerDrop> drops
) {
    public boolean accepts(SkyBlockMob mob) {
        return accepts(mob.getEntityType(), mob.getMobTypes());
    }

    /** Sea creatures never count, even the undead ones that look like zombies. */
    public boolean accepts(EntityType entityType, List<MobType> mobTypes) {
        return targetEntityTypes.contains(entityType)
            && !mobTypes.contains(MobType.AQUATIC)
            && mobTypes.stream().anyMatch(targetMobTypes::contains);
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

    /** Magic Find a player of {@code level} has against this boss. */
    public int bossMagicFind(int level) {
        return levels.stream()
            .filter(reward -> reward.level() <= level)
            .mapToInt(SlayerLevelReward::bossMagicFind)
            .sum();
    }
}
