package net.swofty.type.skyblockgeneric.region;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.type.skyblockgeneric.data.regions.RegionCatalog;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration.MiningTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonIsleRegionTest {

    @ParameterizedTest
    @CsvSource({
            "-364.5, 80, -476.5, STRONGHOLD",
            "-612.5, 100, -786.5, DRAGONTAIL_BANK",
            "-624.5, 101, -794.5, DRAGONTAIL_BAZAAR",
            "-636.5, 103, -784.5, DRAGONTAIL_AUCTION_HOUSE",
            "-549.5, 98, -707.5, DRAGONTAIL_BLACKSMITH",
            "-631.5, 100, -805.5, DRAGONTAIL_TOWNSQUARE",
            "-644.5, 101, -825.5, MINION_SHOP",
            "-583, 116, -688, CHIEFS_HUT",
            "-60.5, 108, -746.5, SCARLETON_AUCTION_HOUSE",
            "-83.5, 108, -775.5, SCARLETON_BANK",
            "-71, 107, -757, SCARLETON_BAZAAR",
            "-82.5, 92, -734.5, SCARLETON_BLACKSMITH",
            "-46.5, 107, -779.5, SCARLETON_MINION_SHOP",
            "-61.5, 107, -812.5, SCARLETON_PLAZA",
            "-119.5, 82, -758.5, MAGE_COUNCIL",
            "-125.5, 92, -761.5, SCARLETON_COMMUNITY_CENTER",
            "-119, 105, -755, THRONE_ROOM",
            "-31, 93, -824.5, IGRUPANS_HOUSE",
            "-533, 118, -904, THE_DUKEDOM"
    })
    void placesAreInTheirZone(double x, double y, double z, RegionType expected) {
        assertEquals(expected, zoneAt(new Pos(x, y, z)));
    }

    @Test
    void elleWaitsOutsideTheGuardedRooms() {
        assertFalse(List.of(RegionType.CHIEFS_HUT, RegionType.THRONE_ROOM).contains(zoneAt(new Pos(-595.5, 108, -670.5))));
        assertFalse(List.of(RegionType.CHIEFS_HUT, RegionType.THRONE_ROOM).contains(zoneAt(new Pos(-125.5, 92, -760.5))));
    }

    @Test
    void eachTownMinesItsOwnBlock() {
        assertTrue(mineable(RegionType.SCARLETON).contains(Material.MYCELIUM));
        assertFalse(mineable(RegionType.SCARLETON).contains(Material.RED_SAND));
        assertTrue(mineable(RegionType.DRAGONTAIL).contains(Material.RED_SAND));
        assertFalse(mineable(RegionType.DRAGONTAIL).contains(Material.MYCELIUM));
    }

    @Test
    void minedBlocksGrowBackUnchanged() {
        Block ripeWart = Block.NETHER_WART.withProperty("age", "3");
        MiningTask wart = mine(ripeWart);
        assertEquals(Block.AIR, wart.getIntermediaryBlock());
        assertEquals(ripeWart, wart.getReviveBlock());

        MiningTask quartz = mine(Block.NETHER_QUARTZ_ORE);
        assertEquals(Block.BEDROCK, quartz.getIntermediaryBlock());
        assertEquals(Block.NETHER_QUARTZ_ORE, quartz.getReviveBlock());
    }

    private static MiningTask mine(Block block) {
        MiningTask task = MiningTask.builder().initialMinedBlock(block).build();
        return RegionType.STRONGHOLD.getMiningHandler().handleStageOne(task, Pos.ZERO);
    }

    private static List<Material> mineable(RegionType type) {
        return type.getMiningHandler().getMineableBlocks(null, Pos.ZERO);
    }

    private static RegionType zoneAt(Pos position) {
        return RegionCatalog.getAllRegions().stream()
                .filter(region -> region.getServerType() == ServerType.SKYBLOCK_CRIMSON_ISLE)
                .filter(region -> region.insideRegion(position))
                .min(Comparator.comparingLong(SkyBlockRegion::getVolume))
                .orElseThrow()
                .getType();
    }
}
