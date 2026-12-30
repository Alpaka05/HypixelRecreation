package net.swofty.type.garden.greenhouse;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlant;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreenhouseTest {
    private static final long DECAY = 1_000;
    private static final double CERTAIN = 1_000;
    private static final GardenGreenhouseService SERVICE = new GardenGreenhouseService();

    private GreenhousePlot plot;
    private Greenhouse greenhouse;

    @BeforeAll
    static void load() {
        GardenConfigRegistry.reload(Path.of("../configuration/skyblock/garden"));
        SERVICE.reload();
    }

    @BeforeEach
    void createGreenhouse() {
        plot = new GreenhousePlot();
        for (int slot = 0; slot < Greenhouse.WIDTH * Greenhouse.WIDTH; slot++) plot.getSlots().add(slot);
        greenhouse = new Greenhouse(plot, SERVICE.getCrops());
    }

    private void plant(String id, int... slots) {
        GreenhouseCrop crop = SERVICE.getCrop(id);
        for (int slot : slots) {
            if (crop.surface() != null) plot.getSoils().put(slot, crop.surface());
            greenhouse.plant(crop, slot, 0);
        }
    }

    private GreenhousePlant at(int slot) {
        Integer anchor = greenhouse.anchor(slot);
        return anchor == null ? null : plot.getPlants().get(anchor);
    }

    private void grow(double chance) {
        greenhouse.grow(1, DECAY, chance, new Random(1));
    }

    @Test
    void everyMutationIsAnItemAndGrowsFromKnownPlants() {
        List<GreenhouseCrop> mutations = SERVICE.getMutations();
        assertEquals(40, mutations.size());
        for (GreenhouseCrop mutation : mutations) {
            assertNotNull(ItemType.get(mutation.id()), mutation.id());
            mutation.spread().keySet().forEach(plant -> assertNotNull(SERVICE.getCrop(plant), mutation.id() + " needs " + plant));
            mutation.drops().keySet().forEach(drop -> assertNotNull(ItemType.get(drop), mutation.id() + " drops " + drop));
            assertTrue(mutation.condition() != null || mutation.spread().values().stream().mapToInt(Integer::intValue).sum() <= 4 * mutation.size() + 4,
                    mutation.id());
            assertTrue(mutation.analysisCopper() > 0 && mutation.firstAnalysisCopper() > 0, mutation.id());
        }
    }

    @Test
    void aMutationNeedsEnoughOfTheRightNeighbors() {
        plant("WHEAT", 44);
        grow(CERTAIN);
        assertNull(at(45));

        plant("WHEAT", 46);
        grow(CERTAIN);
        assertEquals("DUSTGRAIN", at(45).getId());
        assertFalse(at(45).isPlaced());
    }

    @Test
    void nothingAppearsOnLockedSlotsOrTheWrongSoil() {
        plant("WHEAT", 44, 46);
        plot.getSlots().removeIf(slot -> slot != 44 && slot != 46);
        grow(CERTAIN);
        assertEquals(2, plot.getPlants().size());

        plot.getSlots().add(45);
        plot.getSoils().put(45, "SAND");
        grow(CERTAIN);
        assertEquals(2, plot.getPlants().size());
    }

    @Test
    void lonelilyNeedsAFreeSurrounding() {
        plot.getSlots().removeIf(slot -> slot != 0 && slot != 1);
        grow(CERTAIN);
        assertEquals("LONELILY", at(0).getId());
        assertNull(at(1));
    }

    @Test
    void largeMutationsCoverEverySlotTheyStandOn() {
        plant("DUSKBLOOM", 33, 34, 35, 36, 43, 46);
        plant("LONELILY", 53, 56, 63, 64, 65, 66);
        grow(CERTAIN);
        for (int slot : List.of(44, 45, 54, 55)) assertEquals("NOCTILUME", at(slot).getId());
        assertEquals(44, greenhouse.anchor(55));
        assertTrue(Greenhouse.covered(99, 2).isEmpty());
    }

    @Test
    void dryPlantsPauseAndWateredOnesUseTheirWaterUp() {
        plant("WHEAT", 0);
        grow(0);
        assertEquals(0, at(0).getStage());
        at(0).setWater(Greenhouse.MAXIMUM_WATER);
        grow(0);
        assertEquals(1, at(0).getStage());
        assertTrue(at(0).getWater() >= 97 && at(0).getWater() <= 98);
        for (int cycle = 0; cycle < 7; cycle++) grow(0);
        assertTrue(greenhouse.isRipe(at(0)));
    }

    @Test
    void ripePlantsDieInTheEnd() {
        plant("DUSTGRAIN", 0);
        greenhouse.grow(DECAY - 1, DECAY, 0, new Random(1));
        assertEquals("DUSTGRAIN", at(0).getId());
        greenhouse.grow(DECAY, DECAY, 0, new Random(1));
        assertEquals(Greenhouse.DEAD_PLANT, at(0).getId());
        greenhouse.grow(DECAY * 5, DECAY, 0, new Random(1));
        assertEquals(Greenhouse.DEAD_PLANT, at(0).getId());
    }

    @Test
    void immunityTakesTheBadEffectsAway() {
        plant("CACTUS", 0);
        assertEquals(Set.of(GreenhouseEffect.IMPROVED_WATER_RETAIN, GreenhouseEffect.HARVEST_LOSS), greenhouse.effects(1, 1));
        plant("POTATO", 2);
        assertEquals(Set.of(GreenhouseEffect.IMPROVED_WATER_RETAIN, GreenhouseEffect.IMMUNITY), greenhouse.effects(1, 1));
        assertEquals(0, GreenhouseEffect.yieldBonus(greenhouse.effects(1, 1)));
    }

    @Test
    void effectSpreadHandsOnWhatReachesThePlant() {
        plant("WHEAT", 0);
        plant("WILD_ROSE", 1);
        assertEquals(Set.of(GreenhouseEffect.EFFECT_SPREAD, GreenhouseEffect.HARVEST_BOOST), greenhouse.effects(2, 1));
    }

    @Test
    void twoExplosionsCrackATurtlellini() {
        plant("TURTLELLINI", 44);
        for (int blastberry : List.of(43, 45)) {
            plant("BLASTBERRY", blastberry);
            at(blastberry).setPlaced(false);
            greenhouse.remove(blastberry, 1);
        }
        assertEquals("SHELLFRUIT", at(44).getId());

        plant("TURTLELLINI", 0);
        plant("BLASTBERRY", 1);
        greenhouse.remove(1, 1);
        assertEquals(0, at(0).getExplosions());
    }

    @Test
    void theFirstSlotsLieInTheMiddleAndGrowOutwards() {
        List<Integer> slots = Greenhouse.startingSlots(SERVICE.getStartingSlots());
        assertEquals(16, slots.size());
        assertEquals(33, slots.getFirst());
        assertEquals(66, slots.getLast());
        assertTrue(Greenhouse.isAdjacent(Set.copyOf(slots), 32));
        assertFalse(Greenhouse.isAdjacent(Set.copyOf(slots), 22));
    }

    @Test
    void differentCropsSpeedTheGreenhouseUp() {
        GardenData.GardenGreenhouseData data = new GardenData.GardenGreenhouseData();
        data.getGreenhouses().add(plot);
        assertEquals(4 * 3_600_000, SERVICE.getCycleMillis(data));
        plant("WHEAT", 0, 2);
        plant("CARROT", 4);
        plant("DUSTGRAIN", 6);
        assertEquals(0.05, SERVICE.getUniqueCropBonus(data), 1e-9);
        assertEquals(Math.round(4 * 3_600_000 / 1.05), SERVICE.getCycleMillis(data));
    }
}
