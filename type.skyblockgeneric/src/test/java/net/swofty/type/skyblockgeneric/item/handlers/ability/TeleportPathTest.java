package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeleportPathTest {
    private static final double EYE_HEIGHT = 1.62;
    private static final Predicate<BlockVec> FLOOR_AT_63 = block -> block.blockY() > 63;
    /** Looking south (+z) from the middle of the block 0, 64, 0. */
    private static final Pos STANDING = new Pos(0.5, 64, 0.5, 0, 0);

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void levelTeleportKeepsTheFeetOnTheFloor() {
        assertEquals(new BlockVec(0, 64, 8), TeleportPath.transmission(FLOOR_AT_63, STANDING, EYE_HEIGHT, 8));
    }

    @Test
    void wallStopsTheTeleportInFrontOfIt() {
        Predicate<BlockVec> wall = FLOOR_AT_63.and(block -> block.blockZ() != 5);
        assertEquals(new BlockVec(0, 64, 4), TeleportPath.transmission(wall, STANDING, EYE_HEIGHT, 8));
    }

    @Test
    void wallDirectlyInFrontBlocksTheTeleport() {
        Predicate<BlockVec> wall = FLOOR_AT_63.and(block -> block.blockZ() != 1);
        assertNull(TeleportPath.transmission(wall, STANDING, EYE_HEIGHT, 8));
    }

    @Test
    void oneBlockHoleAtEyeHeightCanBePassed() {
        Predicate<BlockVec> hole = FLOOR_AT_63.and(block -> block.blockZ() != 4 || block.blockY() == 65);
        assertEquals(new BlockVec(0, 64, 8), TeleportPath.transmission(hole, STANDING, EYE_HEIGHT, 8));
    }

    @Test
    void destinationAlwaysHasRoomForTheWholePlayer() {
        Predicate<BlockVec> tunnel = FLOOR_AT_63.and(block -> block.blockZ() < 4 || block.blockY() == 65);
        assertEquals(new BlockVec(0, 64, 3), TeleportPath.transmission(tunnel, STANDING, EYE_HEIGHT, 8));
    }

    @Test
    void lookingStraightDownGoesNowhere() {
        assertNull(TeleportPath.transmission(FLOOR_AT_63, STANDING.withPitch(90), EYE_HEIGHT, 8));
    }

    @Test
    void etherwarpLandsOnTopOfTheTargetedBlock() {
        Predicate<BlockVec> pillar = FLOOR_AT_63.and(block -> block.blockZ() != 20 || block.blockY() > 65);
        assertEquals(new BlockVec(0, 66, 20), TeleportPath.etherwarp(pillar, STANDING, EYE_HEIGHT, 57));
    }

    @Test
    void etherwarpNeedsATargetInRangeAndTwoFreeBlocksAboveIt() {
        assertNull(TeleportPath.etherwarp(_ -> true, STANDING, EYE_HEIGHT, 57));
        Predicate<BlockVec> wall = FLOOR_AT_63.and(block -> block.blockZ() != 20);
        assertNull(TeleportPath.etherwarp(wall, STANDING, EYE_HEIGHT, 57));
        assertNull(TeleportPath.etherwarp(FLOOR_AT_63.and(block -> block.blockZ() != 60 || block.blockY() > 65),
                STANDING, EYE_HEIGHT, 57));
    }

    @Test
    void thinBlocksCanBePassedAndBarsCannot() {
        assertTrue(TeleportPath.isPassable(Block.AIR));
        assertTrue(TeleportPath.isPassable(Block.WATER));
        assertTrue(TeleportPath.isPassable(Block.RED_CARPET));
        assertTrue(TeleportPath.isPassable(Block.SHORT_GRASS));
        assertTrue(TeleportPath.isPassable(Block.SNOW.withProperty("layers", "3")));
        assertFalse(TeleportPath.isPassable(Block.SNOW.withProperty("layers", "4")));
        assertFalse(TeleportPath.isPassable(Block.IRON_BARS));
        assertFalse(TeleportPath.isPassable(Block.STONE));
    }
}
