package net.swofty.type.skyblockgeneric.slayer;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;

/**
 * When a Spider or Wolf slayer kill brings a mini-boss, as Hypixel's staff described it: a quest of
 * tier III or higher that got 19 % further since the last one, at least a second in between, and a
 * 20 % roll (30 % from Wolf Slayer 8).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SlayerMiniBossRoll {
    private static final double PROGRESS_BETWEEN = 0.19;
    private static final long PAUSE_MS = 1_000L;

    private static final Map<UUID, Spawn> LAST_SPAWNS = new ConcurrentHashMap<>();

    static boolean hasMiniBosses(SlayerType type) {
        return type == SlayerType.TARANTULA_BROODFATHER || type == SlayerType.SVEN_PACKMASTER;
    }

    static Optional<Kind> roll(UUID player, SlayerQuest quest, int requiredCombatXp, int wolfLevel) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return roll(player, quest, requiredCombatXp, wolfLevel, System.currentTimeMillis(), random.nextDouble(), random.nextDouble());
    }

    static Optional<Kind> roll(UUID player, SlayerQuest quest, int requiredCombatXp, int wolfLevel, long now,
                               double spawnRoll, double strongRoll) {
        if (quest.tier().number() < 3) {
            return Optional.empty();
        }
        Spawn last = LAST_SPAWNS.get(player);
        boolean sameQuest = last != null && last.questStartedAt() == quest.startedAt();
        int progress = quest.combatXp() - (sameQuest ? last.combatXp() : 0);
        if (progress < requiredCombatXp * PROGRESS_BETWEEN
            || (last != null && now - last.at() < PAUSE_MS)
            || spawnRoll >= (wolfLevel >= 8 ? 0.3 : 0.2)) {
            return Optional.empty();
        }
        LAST_SPAWNS.put(player, new Spawn(quest.startedAt(), quest.combatXp(), now));
        return Optional.of(kind(quest.type(), quest.tier(), strongRoll));
    }

    static Kind kind(SlayerType type, SlayerTier tier, double strongRoll) {
        if (type == SlayerType.SVEN_PACKMASTER) {
            boolean strong = strongRoll < 1D / 8D;
            return switch (tier) {
                case IV -> strong ? Kind.SVEN_ALPHA : Kind.SVEN_FOLLOWER;
                case V -> strong ? Kind.PRIMAL_SOUL : Kind.FOLLOWER_SOUL;
                default -> Kind.PACK_ENFORCER;
            };
        }
        return switch (tier) {
            case IV -> strongRoll < 1D / 5D ? Kind.MUTANT_TARANTULA : Kind.TARANTULA_BEAST;
            case V -> strongRoll < 1D / 3D ? Kind.PRIMORDIAL_VISCOUNT : Kind.PRIMORDIAL_JOCKEY;
            default -> Kind.TARANTULA_VERMIN;
        };
    }

    private record Spawn(long questStartedAt, int combatXp, long at) {
    }
}
