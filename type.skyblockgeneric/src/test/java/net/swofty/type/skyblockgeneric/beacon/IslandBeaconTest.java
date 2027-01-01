package net.swofty.type.skyblockgeneric.beacon;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointIslandBeacon;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static net.swofty.type.skyblockgeneric.potion.BuffTestWorld.stat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IslandBeaconTest {
    private static final long HOUR = 3_600_000L;
    private static final long NOW = 1_800_000_000_000L;
    private HypixelTypeLoader originalTypeLoader;
    private BuffTestWorld.TestPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        BuffTestWorld.initialize();
    }

    @BeforeEach
    void join() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_CRIMSON_ISLE);
        player = BuffTestWorld.player(BuffTestWorld.instance(), new Pos(0, 40, 0));
    }

    @AfterEach
    void leave() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void crystalsAddUpAndBurnInRealTime() {
        IslandBeacon beacon = IslandBeacon.placed(5).withStat(BeaconStat.HEALTH);
        assertFalse(beacon.isPowered(NOW));
        assertEquals(0, beacon.minionSpeed(NOW));
        beacon = beacon.fuel(false, NOW).fuel(true, NOW);

        assertEquals(60, beacon.statistics(NOW).getOverall(ItemStatistic.HEALTH), 1e-6);
        assertEquals(11, beacon.minionSpeed(NOW));
        assertEquals(50, beacon.statistics(NOW + 48 * HOUR).getOverall(ItemStatistic.HEALTH), 1e-6);
        assertEquals(10, beacon.minionSpeed(NOW + 48 * HOUR));
        assertEquals(0, beacon.statistics(NOW + 96 * HOUR).getOverall(ItemStatistic.HEALTH));

        IslandBeacon refuelled = beacon.fuel(false, NOW + 200 * HOUR);
        assertTrue(refuelled.isPowered(NOW + 247 * HOUR));
        assertFalse(refuelled.isPowered(NOW + 248 * HOUR));
        assertFalse(refuelled.isScorched(NOW + 201 * HOUR));
    }

    @Test
    void itIsSavedAndProfilesWithoutOneLoad() {
        IslandBeacon beacon = IslandBeacon.placed(3).withStat(BeaconStat.MAGIC_FIND).fuel(true, NOW);
        assertEquals(beacon, IslandBeacon.deserialize(beacon.serialize()));
        assertEquals(IslandBeacon.placed(2), IslandBeacon.deserialize(IslandBeacon.placed(2).serialize()));
        assertEquals(IslandBeacon.NONE, IslandBeacon.deserialize("{}"));
        assertEquals(IslandBeacon.NONE, IslandBeacons.of(player));
    }

    @Test
    void theStatWorksEverywhereAndTheEffectsOnlyAtHome() {
        double strength = stat(player, ItemStatistic.STRENGTH);
        double speed = stat(player, ItemStatistic.SPEED);
        double defense = stat(player, ItemStatistic.DEFENSE);
        place(IslandBeacon.placed(5).withStat(BeaconStat.STRENGTH).fuel(false, System.currentTimeMillis()));
        assertEquals(strength + 10, stat(player, ItemStatistic.STRENGTH), 1e-6);
        assertEquals(speed, stat(player, ItemStatistic.SPEED), 1e-6);
        assertTrue(IslandBeacons.vanillaEffects(player).isEmpty());

        BuffTestWorld.enter(ServerType.SKYBLOCK_ISLAND);
        assertEquals(strength + 50, stat(player, ItemStatistic.STRENGTH), 1e-6);
        assertEquals(speed + 50, stat(player, ItemStatistic.SPEED), 1e-6);
        assertEquals(defense + 40, stat(player, ItemStatistic.DEFENSE), 1e-6);
        assertTrue(IslandBeacons.vanillaEffects(player).containsKey(PotionEffect.JUMP_BOOST));

        place(new IslandBeacon(5, BeaconStat.STRENGTH, System.currentTimeMillis() - 1, 0));
        assertEquals(strength, stat(player, ItemStatistic.STRENGTH), 1e-6);
        assertTrue(IslandBeacons.vanillaEffects(player).isEmpty());
    }

    @Test
    void withoutABeaconNoCrystalIsUsed() {
        assertFalse(IslandBeacons.insertCrystal(player, ItemType.POWER_CRYSTAL, NOW));
    }

    private void place(IslandBeacon beacon) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ISLAND_BEACON, DatapointIslandBeacon.class).setValue(beacon);
    }
}
