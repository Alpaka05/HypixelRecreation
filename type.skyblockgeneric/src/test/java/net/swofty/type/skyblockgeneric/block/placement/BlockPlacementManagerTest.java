package net.swofty.type.skyblockgeneric.block.placement;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.block.placement.rules.WallPlacement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockPlacementManagerTest {
    @BeforeAll
    static void init() {
        MinecraftServer.init();
    }

    @Test
    void onlyWallsConnectLikeWalls() {
        assertTrue(connectsLikeAWall(Block.COBBLESTONE_WALL));
        for (Block block : new Block[]{Block.FIRE, Block.VINE, Block.RED_MUSHROOM_BLOCK, Block.OAK_FENCE}) {
            assertFalse(connectsLikeAWall(block), block.name());
        }
    }

    private static boolean connectsLikeAWall(Block block) {
        BlockPlacementManager.register(block);
        return ((MultiplePlacementRules) MinecraftServer.getBlockManager().getBlockPlacementRule(block))
                .getPlacementRules().stream().anyMatch(WallPlacement.class::isInstance);
    }
}
