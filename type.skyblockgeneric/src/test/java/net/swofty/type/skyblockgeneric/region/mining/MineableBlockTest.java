package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.DwarvenMinesConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.GoldMineConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.MineCoalConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.DiamondReserveConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.GunpowderMinesConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.LapisQuarryConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.ObsidianSanctuaryConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.PigmensDenConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.configurations.deepmines.SlimehillConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MineableBlockTest {
    private static final Pos TITANIUM = new Pos(4, 42, 4);
    private InstanceContainer instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createInstance() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
    }

    @AfterEach
    void cleanup() {
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    static Stream<SkyBlockRegenConfiguration> miningRegions() {
        return Stream.of(new GoldMineConfiguration(), new MineCoalConfiguration(), new DiamondReserveConfiguration(),
                new GunpowderMinesConfiguration(), new LapisQuarryConfiguration(), new ObsidianSanctuaryConfiguration(),
                new PigmensDenConfiguration(), new SlimehillConfiguration(), new DwarvenMinesConfiguration());
    }

    @ParameterizedTest
    @MethodSource("miningRegions")
    void everyBlockOfAMiningRegionCanBeMined(SkyBlockRegenConfiguration region) {
        for (Material material : region.getMineableBlocks(instance, TITANIUM)) {
            assertNotNull(MineableBlock.get(material.block()), material + " can never be broken");
        }
    }

    @Test
    void everyMaterialIsDefinedOnce() {
        Set<Material> seen = new HashSet<>();
        for (MineableBlock block : MineableBlock.values()) {
            assertTrue(seen.add(block.getMaterial()), block + " shares its material with another entry");
        }
    }

    @Test
    void lapisOreResolvesToItsRenamedItem() {
        assertEquals(ItemType.LAPIS_LAZULI_ORE,
                MineableBlock.asBrokenItem(Material.LAPIS_ORE).getAttributeHandler().getPotentialType());
    }

    @Test
    void polishedDioriteIsOnlyTitaniumInsideAMithrilVein() {
        DwarvenMinesConfiguration region = new DwarvenMinesConfiguration();
        instance.setBlock(TITANIUM, Block.POLISHED_DIORITE);
        assertFalse(region.getMineableBlocks(instance, TITANIUM).contains(Material.POLISHED_DIORITE));

        instance.setBlock(TITANIUM.add(1, 0, 0), Block.PRISMARINE);
        assertTrue(region.getMineableBlocks(instance, TITANIUM).contains(Material.POLISHED_DIORITE));
    }
}
