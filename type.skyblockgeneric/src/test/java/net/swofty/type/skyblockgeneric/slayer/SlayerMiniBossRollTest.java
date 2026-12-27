package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minestom.server.MinecraftServer;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.hub.MobRuinsWolf;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs.MobMinionCow;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlayerMiniBossRollTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void needsProgressPauseTierAndLuck() {
        UUID player = UUID.randomUUID();
        assertEquals(Optional.empty(), roll(player, SlayerTier.II, 900, 0, 0.0));
        assertEquals(Optional.empty(), roll(player, SlayerTier.III, 189, 0, 0.0));
        assertEquals(Optional.empty(), roll(player, SlayerTier.III, 190, 0, 0.2));
        assertEquals(Optional.of(Kind.PACK_ENFORCER), roll(player, SlayerTier.III, 190, 0, 0.19));
        assertEquals(Optional.empty(), roll(player, SlayerTier.III, 379, 5_000, 0.0));
        assertEquals(Optional.empty(), roll(player, SlayerTier.III, 380, 500, 0.0));
        assertEquals(Optional.of(Kind.PACK_ENFORCER), roll(player, SlayerTier.III, 380, 5_000, 0.0));
    }

    @Test
    void wolfSlayerEightRaisesTheChance() {
        SlayerQuest quest = quest(SlayerTier.III, 500);
        assertEquals(Optional.empty(), SlayerMiniBossRoll.roll(UUID.randomUUID(), quest, 1_000, 7, 0, 0.25, 0));
        assertTrue(SlayerMiniBossRoll.roll(UUID.randomUUID(), quest, 1_000, 8, 0, 0.25, 0).isPresent());
    }

    @Test
    void picksTheStrongerVariantByTier() {
        assertEquals(Kind.SVEN_ALPHA, SlayerMiniBossRoll.kind(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, 0.12));
        assertEquals(Kind.SVEN_FOLLOWER, SlayerMiniBossRoll.kind(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, 0.13));
        assertEquals(Kind.MUTANT_TARANTULA, SlayerMiniBossRoll.kind(SlayerType.TARANTULA_BROODFATHER, SlayerTier.IV, 0.19));
        assertEquals(Kind.PRIMORDIAL_VISCOUNT, SlayerMiniBossRoll.kind(SlayerType.TARANTULA_BROODFATHER, SlayerTier.V, 0.33));
        assertEquals(Kind.PRIMORDIAL_JOCKEY, SlayerMiniBossRoll.kind(SlayerType.TARANTULA_BROODFATHER, SlayerTier.V, 0.34));
    }

    @Test
    void wolfQuestsCountWolvesButNoOtherAnimals() {
        SlayerDefinition wolves = new SlayerDefinition(SlayerType.SVEN_PACKMASTER, true, Optional.empty(),
            List.of(MobType.ANIMAL), List.of(), Map.of());
        assertTrue(wolves.accepts(new MobRuinsWolf()));
        assertTrue(wolves.accepts(SlayerMiniBossMob.create(UUID.randomUUID(), Kind.SVEN_ALPHA)));
        assertFalse(wolves.accepts(new MobMinionCow()));
    }

    @Test
    void miniBossTagShowsItsOwnMobType() {
        SlayerMiniBossMob vermin = SlayerMiniBossMob.create(UUID.randomUUID(), Kind.TARANTULA_VERMIN);
        assertEquals("[Lv143] Ж Tarantula Vermin 100k/100k❤", vermin.buildNameTag().plain());
    }

    private static Optional<Kind> roll(UUID player, SlayerTier tier, int progress, long now, double spawnRoll) {
        return SlayerMiniBossRoll.roll(player, quest(tier, progress), 1_000, 0, now, spawnRoll, 0.9);
    }

    private static SlayerQuest quest(SlayerTier tier, int combatXp) {
        return new SlayerQuest(SlayerType.SVEN_PACKMASTER, tier, 1L, combatXp, false, null);
    }
}
