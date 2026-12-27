package net.swofty.type.skyblockgeneric.region.mining.handler;

import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShovelMiningHandlerTest {
    private static final int HAND = 1;

    @Test
    void matchesHypixelBreakTimes() {
        assertBreakTime(15, MineableBlock.RED_SAND, HAND);
        assertBreakTime(8, MineableBlock.RED_SAND, ShovelMiningHandler.shovelSpeed("wooden_shovel"));
        assertBreakTime(9, MineableBlock.MYCELIUM, ShovelMiningHandler.shovelSpeed("wooden_shovel"));
        assertBreakTime(9, MineableBlock.GLOWSTONE, HAND);
    }

    @Test
    void fasterShovelsNeverBreakInstantly() {
        assertBreakTime(2, MineableBlock.RED_SAND, ShovelMiningHandler.shovelSpeed("golden_shovel"));
        assertEquals(1, new ShovelMiningHandler(0.01).breakTime(12));
    }

    private static void assertBreakTime(int ticks, MineableBlock block, int toolSpeed) {
        assertEquals(ticks, ((ShovelMiningHandler) block.getMiningHandler()).breakTime(toolSpeed), block.name());
    }
}
