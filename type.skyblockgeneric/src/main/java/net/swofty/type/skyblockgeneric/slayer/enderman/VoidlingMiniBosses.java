package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleSupplier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;
import net.swofty.type.skyblockgeneric.slayer.SlayerQuest;
import org.jetbrains.annotations.Nullable;

/**
 * When a tier III+ Enderman quest brings a mini-boss: a 20 % roll on every kill (30 % with Wolf Slayer 8),
 * once the quest has moved on by 19 % and a second has passed since the last one. On tier IV every fifth is
 * the stronger kind.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VoidlingMiniBosses {
    private static final double CHANCE = 0.2D;
    private static final double WOLF_SLAYER_CHANCE = 0.3D;
    private static final double STRONG_CHANCE = 0.2D;
    private static final double PROGRESS_BETWEEN = 0.19D;
    private static final long PAUSE_MS = 1_000L;

    private static final Map<UUID, LastSpawn> LAST_SPAWNS = new ConcurrentHashMap<>();

    public static @Nullable Kind roll(UUID player, SlayerQuest quest, int requiredCombatXp, boolean wolfSlayerPerk,
                                      long now, DoubleSupplier random) {
        if (quest.tier().number() < 3) {
            return null;
        }
        LastSpawn last = LAST_SPAWNS.get(player);
        boolean sameQuest = last != null && last.questStartedAt() == quest.startedAt();
        int progress = quest.combatXp() - (sameQuest ? last.combatXp() : 0);
        if (progress < requiredCombatXp * PROGRESS_BETWEEN || sameQuest && now - last.at() < PAUSE_MS
            || random.getAsDouble() >= (wolfSlayerPerk ? WOLF_SLAYER_CHANCE : CHANCE)) {
            return null;
        }
        LAST_SPAWNS.put(player, new LastSpawn(quest.startedAt(), quest.combatXp(), now));
        if (quest.tier().number() == 3) {
            return Kind.VOIDLING_DEVOTEE;
        }
        return random.getAsDouble() < STRONG_CHANCE ? Kind.VOIDCRAZED_MANIAC : Kind.VOIDLING_RADICAL;
    }

    private record LastSpawn(long questStartedAt, int combatXp, long at) {
    }
}
