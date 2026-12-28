package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MiningFiestaEventsTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void gemstonesAndOresDropTheirOwnMineral() {
        assertEquals(ItemType.GLOSSY_GEMSTONE, MiningFiestaEvents.drop(MineableBlock.GEMSTONE_RUBY));
        assertEquals(ItemType.REFINED_MINERAL, MiningFiestaEvents.drop(MineableBlock.ORE_COAL));
        assertEquals(ItemType.REFINED_MINERAL, MiningFiestaEvents.drop(MineableBlock.TITANIUM));
        assertNull(MiningFiestaEvents.drop(MineableBlock.STONE));
        assertEquals(0.0025, MiningFiestaEvents.chance(MineableBlock.TITANIUM), 1e-9);
        assertEquals(0.003, MiningFiestaEvents.chance(MineableBlock.GEMSTONE_RUBY), 1e-9);
    }

    @Test
    void plantedCropsAreMineable() {
        assertEquals(MineableBlock.CARROT, MineableBlock.get(Block.CARROTS));
        assertEquals(MineableBlock.POTATO, MineableBlock.get(Block.POTATOES));
        assertEquals(MineableBlock.WHEAT, MineableBlock.get(Block.WHEAT));
    }
}
