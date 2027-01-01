package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.event.actions.custom.loot.VanillaExperienceHandler;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OreReforgeTest {
    private static final int ORES = 400;

    private HypixelTypeLoader originalTypeLoader;
    private InstanceContainer instance;
    private EquipmentTestPlayer player;

    @BeforeAll
    static void initialize() throws IOException {
        MinecraftServer.init();
        EquipmentTestPlayer.loadConfiguration();
        ReforgeLoader.loadAllReforges(new File("../configuration/skyblock/reforges"));
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_DEEP_CAVERNS);
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
        player = new EquipmentTestPlayer(instance);
    }

    @AfterEach
    void cleanup() {
        player.forget();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    private double experiencePerOre(Material ore, boolean playerPlaced) {
        long before = player.getExperience();
        VanillaExperienceHandler handler = new VanillaExperienceHandler();
        for (int mined = 0; mined < ORES; mined++) {
            handler.onOreMined(new CustomBlockBreakEvent(player, ore, Pos.ZERO, List.of(), playerPlaced));
        }
        return (player.getExperience() - before) / (double) ORES;
    }

    @Test
    void magneticDoublesTheExperienceOfOres() {
        assertEquals(3.5, experiencePerOre(Material.LAPIS_ORE, false), 0.5);
        assertEquals(0, experiencePerOre(Material.IRON_ORE, false));
        assertEquals(0, experiencePerOre(Material.LAPIS_ORE, true));

        SkyBlockItem pickaxe = new SkyBlockItem(ItemType.DIAMOND_PICKAXE);
        pickaxe.getAttributeHandler().setReforge("Magnetic");
        player.setItemInMainHand(pickaxe.getItemStack());
        assertEquals(7, experiencePerOre(Material.LAPIS_ORE, false), 1);
    }

    @Test
    void everyAmountOfExperienceFitsTheBar() {
        for (long experience = 0; experience < 3_000; experience++) player.setExperience(experience);
        player.setExperience(394);
        assertEquals(17, player.getLevel());
        assertEquals(0, player.getExp());
    }

    @Test
    void livelyHalvesTheRegeneration() {
        SharedInstance shared = MinecraftServer.getInstanceManager().createSharedInstance(instance);
        long[] due = new long[1];
        SkyBlockRegenConfiguration mining = new SkyBlockRegenConfiguration() {
            private MiningTask broken;

            @Override
            public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
                task.setIntermediaryBlock(Block.COBBLESTONE);
                task.setReviveBlock(task.getInitialMinedBlock());
                return broken = task;
            }

            @Override
            public MiningTask handleStageTwo(MiningTask task, Pos brokenBlock) {
                return MiningTask.never();
            }

            @Override
            public List<Material> getMineableBlocks(Instance instance, Point point) {
                return List.of(Material.COAL_ORE);
            }

            @Override
            public long getRegenerationTime() {
                return 60_000;
            }

            @Override
            public void regenerateTwiceAsFast(Pos block) {
                super.regenerateTwiceAsFast(block);
                due[0] = broken.getRegenerationTime();
            }
        };
        Pos ore = new Pos(1, 1, 1);
        mining.addToQueue(player, ore, shared);
        mining.regenerateTwiceAsFast(ore);

        assertEquals(30_000, due[0] - System.currentTimeMillis(), 2_000);
        MinecraftServer.getInstanceManager().unregisterInstance(shared);
    }
}
