package net.swofty.type.crimsonisle.kuudra;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.crimsonisle.kuudra.KuudraLoot.Kind;
import net.swofty.type.crimsonisle.kuudra.KuudraLoot.Reward;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KuudraLootTest {
    private static final int ROLLS = 20_000;
    private final Random random = new Random(7);

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void everyTierRollsItsOwnTable() {
        for (KuudraTier tier : KuudraTier.values()) {
            List<List<Reward>> chests = IntStream.range(0, ROLLS).mapToObj(_ -> KuudraLoot.rollPaid(tier, 0, random)).toList();
            // Every distinct reward has to exist and to have a name.
            chests.stream().flatMap(List::stream).distinct().forEach(Reward::text);
            double helmets = chests.stream().filter(chest -> chest.getFirst().id().equals("CRIMSON_HELMET")).count() * 100D / ROLLS;
            assertEquals(new double[]{4.31, 4.06, 3.43, 3.09, 2.95}[tier.ordinal()], helmets, 0.6, tier.name());
            assertEquals(tier.compareTo(KuudraTier.BURNING) >= 0,
                    chests.stream().anyMatch(chest -> chest.getFirst().id().equals("MANDRAA")), tier.name());
            assertEquals(tier.compareTo(KuudraTier.FIERY) >= 0,
                    chests.stream().anyMatch(chest -> chest.get(1).id().equals("HEAVY_PEARL")), tier.name());
            assertEquals(new int[]{80, 200, 400, 800, 2_000}[tier.ordinal()], chests.getFirst().get(3).amount());
        }
    }

    @Test
    void chestsHoldVitalityBooksAndTheMandible() {
        List<Reward> second = IntStream.range(0, ROLLS)
                .mapToObj(_ -> KuudraLoot.rollPaid(KuudraTier.INFERNAL, 0, random).get(1)).toList();
        List.of("VIVACIOUS_VITALITY", "HARDENED_VITALITY", "VAMPIRIC_VITALITY", "STRONG_VITALITY").forEach(book ->
                assertTrue(second.stream().anyMatch(reward -> reward.id().equals(book) && reward.level() == 5), book));
        assertEquals(1.38, second.stream().filter(reward -> reward.id().equals("KUUDRA_MANDIBLE")).count() * 100D / ROLLS, 0.4);
        assertTrue(IntStream.range(0, ROLLS).mapToObj(_ -> KuudraLoot.rollPaid(KuudraTier.BASIC, 0, random).get(1))
                .noneMatch(reward -> reward.id().equals("KUUDRA_MANDIBLE")));
    }

    @Test
    void theWheelOfFateOnlyFindsBetterShards() {
        Reward shard = new Reward(Kind.SHARD, "Bezal", 1, 0);
        for (int roll = 0; roll < 200; roll++) {
            Reward better = KuudraLoot.rerollShard(shard, KuudraTier.INFERNAL, random);
            assertTrue(better.shard().rarity().compareTo(shard.shard().rarity()) > 0);
        }
        assertNull(KuudraLoot.rerollShard(shard, KuudraTier.BASIC, random), "Basic only has one shard");
        assertNull(KuudraLoot.rerollShard(new Reward(Kind.ITEM, "MANDRAA", 1, 0), KuudraTier.INFERNAL, random));
    }
}
