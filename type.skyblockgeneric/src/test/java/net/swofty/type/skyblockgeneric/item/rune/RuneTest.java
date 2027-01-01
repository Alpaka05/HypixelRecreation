package net.swofty.type.skyblockgeneric.item.rune;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.ServerPacket;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeRuneInfusedWith;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.entity.ArrowEntityImpl;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.LoreUpdateComponent;
import net.swofty.type.skyblockgeneric.item.components.RuneComponent;
import net.swofty.type.skyblockgeneric.item.components.RuneableComponent;
import net.swofty.type.skyblockgeneric.item.components.RuneableComponent.RuneApplicableTo;
import net.swofty.type.skyblockgeneric.item.events.RuneItemEvent;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RuneTest {
    private final List<ParticlePacket> particles = new ArrayList<>();
    private HypixelTypeLoader originalTypeLoader;
    private InstanceContainer instance;
    private EquipmentTestPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        MinecraftServer.init();
        EquipmentTestPlayer.loadConfiguration();
        for (String file : List.of("runes.yml", "weapons.yml", "vanilla/items/tools/hoes.yml")) {
            EquipmentTestPlayer.parse(Path.of("../configuration/skyblock/items").resolve(file));
        }
    }

    @BeforeEach
    void join() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_HUB);
        instance = new InstanceContainer(UUID.randomUUID(), DimensionType.OVERWORLD) {
            @Override
            public void sendGroupedPacket(ServerPacket packet) {
                if (packet instanceof ParticlePacket particle) particles.add(particle);
            }
        };
        MinecraftServer.getInstanceManager().registerInstance(instance);
        instance.loadChunk(0, 0).join();
        player = new EquipmentTestPlayer(instance);
    }

    @AfterEach
    void leave() {
        player.forget();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void blazeSlayerRunesFitTheirItemsFromRunecraftingLevelTwentyFive() {
        for (ItemType type : List.of(ItemType.LAVATEARS_RUNE, ItemType.FIERY_BURST_RUNE)) {
            SkyBlockItem rune = new SkyBlockItem(type);
            assertEquals(25, rune.getComponent(RuneComponent.class).getRequiredLevel());
            assertEquals(Rarity.LEGENDARY, rune.getAttributeHandler().getRarity());
        }
        RuneApplicableTo bow = applicable(ItemType.JUJU_SHORTBOW);
        RuneApplicableTo sword = applicable(ItemType.HEARTFIRE_DAGGER);
        RuneApplicableTo hoe = applicable(ItemType.DIAMOND_HOE);
        assertTrue(RuneApplicableTo.BOWS.accepts(bow));
        assertFalse(RuneApplicableTo.BOWS.accepts(sword));
        assertTrue(RuneApplicableTo.WEAPONS.accepts(bow));
        assertTrue(RuneApplicableTo.FARMING_TOOLS.accepts(hoe));
        assertFalse(RuneApplicableTo.FARMING_TOOLS.accepts(sword));
    }

    @Test
    void aMaxedRuneCannotBeFusedAccordingToItsLore() {
        assertEquals(List.of("Apply this rune to bows or fuse two", "together at the Runic Pedestal!"), usage(1));
        assertEquals(List.of("Apply this rune to bows at the Runic", "Pedestal!"), usage(3));
    }

    @Test
    void onlyTheRequestedRuneIsFound() {
        hold(ItemType.JUJU_SHORTBOW, ItemType.LAVATEARS_RUNE, 2);
        assertNull(player.getStatistics().getItemWithRune(ItemType.BLOOD_RUNE));
        assertNotNull(player.getStatistics().getItemWithRune(ItemType.LAVATEARS_RUNE));
    }

    @Test
    void fieryBurstBurnsHarvestedCrops() {
        List<SkyBlockItem> drops = List.of(new SkyBlockItem(ItemType.STICK));
        CustomBlockBreakEvent harvest = new CustomBlockBreakEvent(player, Material.WHEAT, new Pos(1, 1, 1), drops, false);
        hold(ItemType.DIAMOND_HOE, ItemType.BLOOD_RUNE, 3);
        new RuneItemEvent().onHarvest(harvest);
        assertTrue(particles.isEmpty());

        hold(ItemType.DIAMOND_HOE, ItemType.FIERY_BURST_RUNE, 3);
        new RuneItemEvent().onHarvest(harvest);
        assertEquals(List.of(Particle.FLAME), particles.stream().map(ParticlePacket::particle).toList());
    }

    @Test
    void lavatearsDripFromTheArrow() {
        ArrowEntityImpl arrow = new ArrowEntityImpl(player, new SkyBlockItem(ItemType.FLINT_ARROW));
        arrow.setInstance(instance, new Pos(8, 40, 8)).join();
        arrow.tick(1);
        assertTrue(particles.isEmpty());
        arrow.setLavatearsLevel(2);
        arrow.tick(2);
        assertEquals(1, particles.size());
        assertEquals(Particle.DRIPPING_LAVA, particles.getFirst().particle());
        assertEquals(2, particles.getFirst().particleCount());
        arrow.remove();
    }

    private static RuneApplicableTo applicable(ItemType type) {
        return new SkyBlockItem(type).getComponent(RuneableComponent.class).getRuneApplicableTo();
    }

    private static List<String> usage(int level) {
        SkyBlockItem rune = new SkyBlockItem(ItemType.LAVATEARS_RUNE);
        rune.getAttributeHandler().setRuneLevel(level);
        return rune.getComponent(LoreUpdateComponent.class).getHandler().loreGenerator().apply(rune, null);
    }

    private void hold(ItemType tool, ItemType rune, int level) {
        SkyBlockItem item = new SkyBlockItem(tool);
        item.getAttributeHandler().setRuneData(new ItemAttributeRuneInfusedWith.RuneData(level, rune));
        player.getInventory().setItemStack(player.getHeldSlot(), item.getItemStack());
    }
}
