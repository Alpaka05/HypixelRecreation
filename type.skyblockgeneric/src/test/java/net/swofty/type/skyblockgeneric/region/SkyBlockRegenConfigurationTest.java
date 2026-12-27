package net.swofty.type.skyblockgeneric.region;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SkyBlockRegenConfigurationTest {
    @Test
    void miningABlockWhileTheRegenerationLoopIteratesIsSafe() {
        StubConfiguration configuration = new StubConfiguration();
        configuration.activeMiningTasks.add(SkyBlockRegenConfiguration.MiningTask.never());
        configuration.activeMiningTasks.add(SkyBlockRegenConfiguration.MiningTask.never());

        assertDoesNotThrow(() -> configuration.activeMiningTasks.forEach(task ->
                configuration.activeMiningTasks.add(SkyBlockRegenConfiguration.MiningTask.never())));
    }

    @Test
    void aBlockWithoutChanceIsNeverPicked() {
        for (int i = 0; i < 1000; i++) {
            assertEquals(Block.STONE, SkyBlockRegenConfiguration.getRandomBlock(
                    new SkyBlockRegenConfiguration.RegenerationConfig(0, Block.DIAMOND_ORE),
                    new SkyBlockRegenConfiguration.RegenerationConfig(2, Block.STONE)));
        }
    }

    private static final class StubConfiguration extends SkyBlockRegenConfiguration {
        @Override
        public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
            return task;
        }

        @Override
        public MiningTask handleStageTwo(MiningTask task, Pos brokenBlock) {
            return task;
        }

        @Override
        public List<Material> getMineableBlocks(Instance instance, Point point) {
            return List.of();
        }

        @Override
        public long getRegenerationTime() {
            return 0;
        }
    }
}
