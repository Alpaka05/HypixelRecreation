package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KuudraArmorEffectsTest {
    private static final Set<ItemType> INFERNAL_CRIMSON = Set.of(ItemType.INFERNAL_CRIMSON_HELMET,
            ItemType.INFERNAL_CRIMSON_CHESTPLATE, ItemType.INFERNAL_CRIMSON_LEGGINGS, ItemType.INFERNAL_CRIMSON_BOOTS);

    @Test
    void prestigedPiecesCountTowardsTheirSet() {
        assertEquals(ArmorSetRegistry.CRIMSON, ArmorSetRegistry.getArmorSet(ItemType.FIERY_CRIMSON_HELMET));
        assertEquals(ArmorSetRegistry.CRIMSON, ArmorSetRegistry.getArmorSet(ItemType.CRIMSON_BOOTS,
                ItemType.HOT_CRIMSON_LEGGINGS, ItemType.BURNING_CRIMSON_CHESTPLATE, ItemType.INFERNAL_CRIMSON_HELMET));
        assertEquals(4, ArmorSetContext.preview(ArmorSetRegistry.CRIMSON, INFERNAL_CRIMSON).wornPieces());
        assertEquals(0, ArmorSetContext.preview(ArmorSetRegistry.TERROR, INFERNAL_CRIMSON).wornPieces());
    }

    @Test
    void theLowestWornTierDecidesTheBonus() {
        var mixed = ArmorSetContext.preview(ArmorSetRegistry.CRIMSON,
                Set.of(ItemType.INFERNAL_CRIMSON_HELMET, ItemType.HOT_CRIMSON_BOOTS, ItemType.TERROR_LEGGINGS));
        assertEquals(2, mixed.wornPieces());
        assertEquals(KuudraTier.HOT, mixed.lowestTier());
    }

    @Test
    void bonusesNeedTwoPieces() {
        var effect = ArmorSetRegistry.CRIMSON.getEffects().getFirst();
        assertFalse(effect.isActive(ArmorSetContext.preview(ArmorSetRegistry.CRIMSON, Set.of(ItemType.CRIMSON_HELMET))));
        assertTrue(effect.isActive(ArmorSetContext.preview(ArmorSetRegistry.CRIMSON,
                Set.of(ItemType.CRIMSON_HELMET, ItemType.HOT_CRIMSON_BOOTS))));
    }

    @Test
    void swipeDamageFollowsTierAndPiecesAndIgnoresAdditiveDamage() {
        assertEquals(3, CrimsonDominusEffect.swipeMultiplier(ArmorSetContext.preview(ArmorSetRegistry.CRIMSON, INFERNAL_CRIMSON)));
        assertEquals(1, CrimsonDominusEffect.swipeMultiplier(ArmorSetContext.preview(ArmorSetRegistry.CRIMSON,
                Set.of(ItemType.CRIMSON_HELMET, ItemType.CRIMSON_CHESTPLATE, ItemType.CRIMSON_LEGGINGS))));
        assertEquals(250, CrimsonDominusEffect.swipeDamage(1000, 12, 3));
    }

    @Test
    void hydraStrikeDamagePerStackMatchesTheWikiTable() {
        assertEquals(0.02, TerrorHydraStrikeEffect.damagePerStack(ArmorSetContext.preview(ArmorSetRegistry.TERROR,
                Set.of(ItemType.TERROR_HELMET, ItemType.TERROR_BOOTS))), 1e-9);
        assertEquals(0.1275, TerrorHydraStrikeEffect.damagePerStack(ArmorSetContext.preview(ArmorSetRegistry.TERROR,
                Set.of(ItemType.FIERY_TERROR_HELMET, ItemType.FIERY_TERROR_CHESTPLATE,
                        ItemType.FIERY_TERROR_LEGGINGS, ItemType.FIERY_TERROR_BOOTS))), 1e-9);
    }

    @Test
    void groundPoundScalesWithEffectiveHealthUpToItsCap() {
        assertEquals(3000, FervorFervorEffect.groundPoundDamage(ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 1000D).withBase(ItemStatistic.DEFENSE, 200D).build()));
        assertEquals(25_000_000, FervorFervorEffect.groundPoundDamage(ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 1e9).build()));
        assertEquals(1, FervorFervorEffect.groundPounds(KuudraTier.HOT));
        assertEquals(2, FervorFervorEffect.groundPounds(KuudraTier.BURNING));
        assertEquals(10, FervorFervorEffect.groundPoundRadius(KuudraTier.INFERNAL));
    }

    @Test
    void spiritIsGainedFromTheWearerAndFourSupportersPerCooldown() {
        UUID wearer = UUID.randomUUID();
        Map<UUID, Long> gains = new HashMap<>();
        for (int i = 0; i < 4; i++) {
            UUID supporter = UUID.randomUUID();
            assertTrue(HollowSpiritEffect.canGainFrom(gains, wearer, supporter, 0, 1000));
            gains.put(supporter, 0L);
            assertFalse(HollowSpiritEffect.canGainFrom(gains, wearer, supporter, 999, 1000));
        }
        UUID fifth = UUID.randomUUID();
        assertFalse(HollowSpiritEffect.canGainFrom(gains, wearer, fifth, 500, 1000));
        assertTrue(HollowSpiritEffect.canGainFrom(gains, wearer, wearer, 500, 1000));
        assertTrue(HollowSpiritEffect.canGainFrom(gains, wearer, fifth, 1000, 1000));
    }

    @Test
    void descriptionsShowTheValuesOfTheWornTier() {
        String dominus = String.join(" ", ArmorSetRegistry.CRIMSON.getEffects().getFirst()
                .getDescription(ArmorSetContext.preview(ArmorSetRegistry.CRIMSON, INFERNAL_CRIMSON)));
        assertTrue(dominus.contains("0.5s") && dominus.contains("10s") && dominus.contains("+10% Damage"), dominus);
        List<String> spirit = ArmorSetRegistry.HOLLOW.getEffects().getFirst()
                .getDescription(ArmorSetContext.preview(ArmorSetRegistry.HOLLOW, Set.of()));
        assertTrue(spirit.get(1).contains("<red>10</red> Stacks"), spirit.get(1));
    }

    @Test
    void anUnwornPieceDescribesItsOwnTier() {
        var context = ArmorSetContext.forLore(ArmorSetRegistry.HOLLOW, null, Set.of(), ItemType.INFERNAL_HOLLOW_BOOTS);
        String spirit = String.join(" ", ArmorSetRegistry.HOLLOW.getEffects().getFirst().getDescription(context));
        assertTrue(spirit.contains("<red>40</red> Stacks"), spirit);
        assertEquals(0, context.wornPieces());
    }
}
