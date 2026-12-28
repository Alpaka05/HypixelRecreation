package net.swofty.type.skyblockgeneric.slayer;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * @param miniBossXp quest progress at the last mini-boss spawn
 * @param slain      the boss is dead and the Slayer XP waits to be claimed
 */
public record SlayerQuest(
    SlayerType type,
    SlayerTier tier,
    long startedAt,
    int combatXp,
    int miniBossXp,
    boolean bossSpawned,
    boolean slain,
    @Nullable UUID bossUuid
) {
    public static SlayerQuest start(SlayerType type, SlayerTier tier) {
        return new SlayerQuest(type, tier, System.currentTimeMillis(), 0, 0, false, false, null);
    }

    public SlayerQuest addCombatXp(int amount, int requiredCombatXp) {
        return new SlayerQuest(type, tier, startedAt, Math.min(requiredCombatXp, combatXp + amount), miniBossXp,
            false, false, null);
    }

    public SlayerQuest markMiniBossSpawned() {
        return new SlayerQuest(type, tier, startedAt, combatXp, combatXp, false, false, null);
    }

    public SlayerQuest markBossSpawned(UUID bossUuid) {
        return new SlayerQuest(type, tier, startedAt, combatXp, miniBossXp, true, false, bossUuid);
    }

    public SlayerQuest markSlain() {
        return new SlayerQuest(type, tier, startedAt, combatXp, miniBossXp, true, true, bossUuid);
    }

    public boolean fightingBoss() {
        return bossSpawned && !slain;
    }
}
