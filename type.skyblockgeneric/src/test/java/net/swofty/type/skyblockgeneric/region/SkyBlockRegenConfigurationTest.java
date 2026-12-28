package net.swofty.type.skyblockgeneric.region;

import net.minestom.server.instance.block.Block;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;

class SkyBlockRegenConfigurationTest {
    @Test
    void aBlockWithoutChanceIsNeverPicked() {
        for (int i = 0; i < 1000; i++) {
            assertEquals(Block.STONE, SkyBlockRegenConfiguration.getRandomBlock(
                    new SkyBlockRegenConfiguration.RegenerationConfig(0, Block.DIAMOND_ORE),
                    new SkyBlockRegenConfiguration.RegenerationConfig(2, Block.STONE)));
        }
    }
}
