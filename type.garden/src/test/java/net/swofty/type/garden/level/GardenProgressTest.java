package net.swofty.type.garden.level;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.composter.GardenComposterService;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.garden.config.GardenPlotDefinition;
import net.swofty.type.garden.config.GardenRegion;
import net.swofty.type.garden.milestone.GardenMilestoneService;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GardenProgressTest {
    private static final GardenLevelService LEVELS = new GardenLevelService();
    private static final GardenMilestoneService MILESTONES = new GardenMilestoneService();

    @BeforeAll
    static void load() {
        if (MinecraftServer.process() == null) MinecraftServer.init();
        GardenConfigRegistry.reload(Path.of("../configuration/skyblock/garden"));
        LEVELS.reload();
        MILESTONES.reload();
    }

    @Test
    void experienceRaisesTheLevelButNeverLowersIt() {
        assertEquals(1, LEVELS.levelFor(69, 1));
        assertEquals(2, LEVELS.levelFor(70, 1));
        assertEquals(10, LEVELS.levelFor(10_120, 1));
        assertEquals(15, LEVELS.levelFor(60_120, 1));
        assertEquals(15, LEVELS.levelFor(1_000_000, 1));
        assertEquals(7, LEVELS.levelFor(0, 7));
    }

    @Test
    void everyCropIsUnlockedByALevel() {
        assertEquals(1, LEVELS.getCropUnlockLevel("WHEAT"));
        assertEquals(10, LEVELS.getCropUnlockLevel("NETHER_WART"));
        assertEquals(12, LEVELS.getCropUnlockLevel("WILD_ROSE"));
        GardenData.GardenCoreData core = new GardenData.GardenCoreData();
        core.setLevel(15);
        assertEquals(140, LEVELS.getCropGrowth(core, new GardenData.GardenGreenhouseData()));
    }

    @Test
    void everyCropHasFortySixMilestones() {
        for (FarmingCrop crop : FarmingCrop.values()) {
            GardenMilestoneService.CropMilestoneDefinition definition = MILESTONES.getCropDefinition(crop.name());
            assertNotNull(definition, crop.name());
            assertEquals(46, definition.tiers().size(), crop.name());
            assertTrue(definition.tiers().stream().allMatch(tier -> tier.skyblockXp() == 1), crop.name());
        }
        assertEquals(66_244_500, MILESTONES.getCropDefinition("CARROT").tiers().getLast().cumulativeAmount());
        assertEquals(2_500, MILESTONES.getVisitorTrack("OFFERS_ACCEPTED").tiers().getLast().cumulativeAmount());
        assertEquals(300, MILESTONES.getVisitorTrack("UNIQUE_SERVED").tiers().getLast().cumulativeAmount());
    }

    @Test
    void plotsAreNumberedFromTheBarnOutwards() {
        List<Integer> numbers = GardenConfigRegistry.getMapList(GardenConfigRegistry.getConfig("plots.yml"), "plots").stream().map(entry -> {
            Map<String, Object> bounds = GardenConfigRegistry.getSection(entry, "bounds");
            GardenPlotDefinition plot = new GardenPlotDefinition(GardenConfigRegistry.getString(entry, "id", ""), "", "", 0, false, new GardenRegion(
                GardenConfigRegistry.getInt(bounds, "min_x", 0), GardenConfigRegistry.getInt(bounds, "max_x", 0),
                GardenConfigRegistry.getInt(bounds, "min_z", 0), GardenConfigRegistry.getInt(bounds, "max_z", 0)));
            if (plot.id().equals("central")) assertEquals(0, plot.number());
            if (plot.id().equals("north")) assertEquals(1, plot.number());
            if (plot.id().equals("south_east_far")) assertEquals(24, plot.number());
            return plot.number();
        }).sorted().toList();
        assertEquals(IntStream.range(0, 25).boxed().toList(), numbers);
    }

    @Test
    void composterUpgradesCostKnownItems() {
        GardenComposterService composter = new GardenComposterService();
        composter.reload();
        for (String branch : List.of("speed", "multi_drop", "fuel_cap", "organic_matter_cap", "cost_reduction")) {
            assertEquals(25, composter.getMaximumTier(branch), branch);
            for (int tier = 1; tier <= 25; tier++) {
                Map<String, Object> upgrade = composter.getUpgrade(branch, tier);
                assertTrue(GardenConfigRegistry.getInt(upgrade, "copper", 0) > 0);
                GardenConfigRegistry.getSection(upgrade, "items").keySet().forEach(item -> assertNotNull(ItemType.get(item), item));
            }
        }
    }
}
