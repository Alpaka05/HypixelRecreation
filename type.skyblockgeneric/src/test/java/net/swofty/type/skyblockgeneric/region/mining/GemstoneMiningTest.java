package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.data.regions.RegionCatalog;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration.MiningTask;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GemstoneMiningTest {

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @CsvSource({
            "GLACITE_TUNNELS, RED_STAINED_GLASS, true",
            "GLACITE_TUNNELS, BLACK_STAINED_GLASS_PANE, true",
            "GLACITE_TUNNELS, WHITE_STAINED_GLASS, false",
            "SMOLDERING_TOMB, WHITE_STAINED_GLASS_PANE, true",
            "SMOLDERING_TOMB, RED_STAINED_GLASS, false",
            "DWARVEN_BASE_CAMP, RED_STAINED_GLASS, false",
            "ROYAL_PALACE, PURPLE_STAINED_GLASS, false",
            "STRONGHOLD, WHITE_STAINED_GLASS, false"
    })
    void gemstonesAreOnlyMinedInTheirZones(RegionType region, String material, boolean mineable) {
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
        assertEquals(mineable, region.getMiningHandler().getMineableBlocks(instance, new Pos(4, 42, 4))
                .contains(Material.fromKey(material.toLowerCase())));
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @ParameterizedTest
    @CsvSource({
            "-7, 126, 227, DWARVEN_BASE_CAMP",
            "18, 125, 230, DWARVEN_BASE_CAMP",
            "4, 128, 283, GLACITE_TUNNELS",
            "-19, 150, 238, GLACITE_TUNNELS",
            "27, 122, 390, GLACITE_TUNNELS",
            "5, 220, 25, DWARVEN_MINES"
    })
    void theTunnelsLieBehindTheBaseCamp(double x, double y, double z, RegionType expected) {
        assertEquals(expected, RegionCatalog.getAllRegions().stream()
                .filter(region -> region.getServerType() == ServerType.SKYBLOCK_DWARVEN_MINES)
                .filter(region -> region.insideRegion(new Pos(x, y, z)))
                .min(Comparator.comparingLong(SkyBlockRegion::getVolume)).orElseThrow().getType());
    }

    @Test
    void veinsBreakAwayAndGrowBackLaterThanTheRock() {
        Block shard = Block.WHITE_STAINED_GLASS_PANE.withProperty("north", "true");
        MiningTask gemstone = mine(shard);
        assertEquals(Block.AIR, gemstone.getIntermediaryBlock());
        assertEquals(shard, gemstone.getReviveBlock());
        assertTrue(gemstone.getRegenerationTime() > System.currentTimeMillis() + 170_000);

        assertEquals(Block.BEDROCK, mine(Block.NETHERRACK).getIntermediaryBlock());
    }

    @Test
    void pristineTurnsRoughGemstonesIntoFlawedOnes() {
        List<SkyBlockItem> untouched = drops();
        RegionMining.refineGemstones(untouched, 0);
        assertEquals(List.of(ItemType.ROUGH_OPAL_GEM), types(untouched));

        List<SkyBlockItem> refined = drops();
        RegionMining.refineGemstones(refined, 100);
        assertEquals(List.of(ItemType.FLAWED_OPAL_GEM), types(refined));
        assertEquals(4, refined.getFirst().getAmount());

        List<SkyBlockItem> mixed = new ArrayList<>(List.of(new SkyBlockItem(ItemType.ROUGH_OPAL_GEM, 1000)));
        RegionMining.refineGemstones(mixed, 50);
        assertEquals(1000, mixed.stream().mapToInt(SkyBlockItem::getAmount).sum());
        assertEquals(500, mixed.getLast().getAmount(), 100);
    }

    @Test
    void gemstonesNeedTheirBreakingPower() {
        assertEquals(6, MineableBlock.GEMSTONE_RUBY.getMiningPowerRequirement());
        assertEquals(7, MineableBlock.GEMSTONE_OPAL_SHARD.getMiningPowerRequirement());
        assertEquals(9, MineableBlock.GEMSTONE_ONYX.getMiningPowerRequirement());
        assertEquals("Opal Gemstone", MineableBlock.GEMSTONE_OPAL_SHARD.getDisplayName());
        assertFalse(MineableBlock.GEMSTONE_RUBY.isOre());
    }

    private static MiningTask mine(Block block) {
        return RegionType.SMOLDERING_TOMB.getMiningHandler()
                .handleStageOne(MiningTask.builder().initialMinedBlock(block).build(), Pos.ZERO);
    }

    private static List<SkyBlockItem> drops() {
        return new ArrayList<>(List.of(new SkyBlockItem(ItemType.ROUGH_OPAL_GEM, 4)));
    }

    private static List<ItemType> types(List<SkyBlockItem> items) {
        return items.stream().map(item -> item.getAttributeHandler().getPotentialType()).toList();
    }
}
