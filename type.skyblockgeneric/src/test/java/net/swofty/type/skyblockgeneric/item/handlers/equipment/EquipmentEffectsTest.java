package net.swofty.type.skyblockgeneric.item.handlers.equipment;

import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobCrimsonBlaze;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.island.MobCow;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.gui.inventories.GUISynthesizer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentEffectsTest {
    private HypixelTypeLoader originalTypeLoader;
    private InstanceContainer instance;
    private EquipmentTestPlayer player;

    @BeforeAll
    static void initialize() throws IOException {
        MinecraftServer.init();
        EquipmentTestPlayer.loadConfiguration();
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_HUB);
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
        player = new EquipmentTestPlayer(instance);
    }

    @AfterEach
    void cleanup() {
        player.forget();
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void cocoonsHatchTheSameKindOfMob() {
        SlayerMiniBossMob miniBoss = SlayerMiniBossMob.create(player.getUuid(), SlayerMiniBossMob.Kind.values()[0]);
        assertEquals(miniBoss.kind(), ((SlayerMiniBossMob) EquipmentEffects.hatch(player, miniBoss)).kind());

        SeaCreatureMob taurus = SeaCreatureMob.create(LavaSeaCreatureProfiles.TAURUS);
        SeaCreatureMob hatched = (SeaCreatureMob) EquipmentEffects.hatch(player, taurus);
        assertEquals("TAURUS", hatched.getMobID());
        assertFalse(hatched.isCountingTowardsCap());

        MobRegistry registry = new MobRegistry(MobCow.class);
        MobRegistry.REGISTERED_MOBS.add(registry);
        try {
            assertInstanceOf(MobCow.class, EquipmentEffects.hatch(player, new MobCow()));
        } finally {
            MobRegistry.REGISTERED_MOBS.remove(registry);
        }
    }

    @Test
    void statisticsAndEnchantmentsOfEquipmentCount() {
        player.getSkills().setRaw(player, SkillCategories.ENCHANTING, 1_000_000D);
        double health = player.stat(ItemStatistic.HEALTH);
        double strength = player.stat(ItemStatistic.STRENGTH);
        SkyBlockItem necklace = new SkyBlockItem(ItemType.MOLTEN_NECKLACE);
        necklace.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.GROWTH, 5));

        player.wear(necklace);

        double enchantment = EnchantmentType.GROWTH.getEnch().getStatistics(5).getOverall(ItemStatistic.HEALTH);
        assertTrue(enchantment > 0);
        assertEquals(health + 30 + enchantment, player.stat(ItemStatistic.HEALTH), 1e-6);
        assertEquals(strength + 20, player.stat(ItemStatistic.STRENGTH), 1e-6);
    }

    @Test
    void blazeSlayerEquipmentStrengthensHits() {
        MobCrimsonBlaze blaze = new MobCrimsonBlaze();
        MobCow cow = new MobCow();
        assertEquals(100, EquipmentEffects.modifyOutgoingDamage(player, blaze, 100));

        player.wear(ItemType.DEMONLORD_GAUNTLET, ItemType.ANNIHILATION_CLOAK);

        assertEquals(115, EquipmentEffects.modifyOutgoingDamage(player, blaze, 100), 1e-6);
        assertEquals(100, EquipmentEffects.modifyOutgoingDamage(player, cow, 100), 1e-6);
    }

    @Test
    void scourgeCloakTurnsFireIntoTheNextHit() {
        player.wear(ItemType.SCOURGE_CLOAK);
        MobCow cow = new MobCow();

        assertEquals(10, EquipmentEffects.modifyFireDamage(player, DamageType.FALL, 10), 1e-6);
        assertEquals(1010, EquipmentEffects.modifyFireDamage(player, DamageType.ON_FIRE, 10), 1e-3);
        assertEquals(302, EquipmentEffects.modifyOutgoingDamage(player, cow, 100), 1e-3);
        assertEquals(100, EquipmentEffects.modifyOutgoingDamage(player, cow, 100), 1e-6);
    }

    @Test
    void enderEquipmentDoublesOnTheEnd() {
        double health = player.stat(ItemStatistic.HEALTH);
        player.wear(ItemType.ENDER_NECKLACE, ItemType.DRAGONFADE_CLOAK);
        assertEquals(health + 15 + 30, player.stat(ItemStatistic.HEALTH), 1e-6);

        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_THE_END);

        assertEquals(health + 2 * 15 + 3 * 30, player.stat(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void arachneEquipmentCountsTowardsTheSetBonus() {
        double health = player.stat(ItemStatistic.HEALTH);
        player.wear(ItemType.ARACHNE_NECKLACE, ItemType.ARACHNE_CLOAK, ItemType.ARACHNE_BELT, ItemType.ARACHNE_GLOVES);

        assertEquals(health + 4 * 10 + 20, player.stat(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void boneNecklaceGrantsDefensePerNearbyEnemy() {
        player.wear(ItemType.BONE_NECKLACE);
        double alone = player.stat(ItemStatistic.DEFENSE);
        for (int i = 0; i < 12; i++) new MobCow().setInstance(instance, new Pos(1, 0, 1)).join();

        assertEquals(alone + 30, player.stat(ItemStatistic.DEFENSE), 1e-6);
    }

    @Test
    void synthesizerTakesItemsUpToItsMaximum() {
        SkyBlockItem synthesizer = new SkyBlockItem(ItemType.SYNTHESIZER_V1);
        player.setItemInMainHand(synthesizer.getItemStack());
        player.getInventory().setItemStack(4, new SkyBlockItem(ItemType.X).getItemStack().withAmount(40));

        GUISynthesizer.synthesize(player, synthesizer, GUISynthesizer.ingredients(ItemType.SYNTHESIZER_V1).getFirst());

        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        assertEquals(30, held.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH), 1e-6);
        assertEquals(10, player.getAmountInInventory(ItemType.X));
        double health = player.stat(ItemStatistic.HEALTH);
        player.wear(held);
        assertEquals(health + 30, player.stat(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void craftableEquipmentIsEquipment() {
        for (ItemType type : List.of(ItemType.DEMONLORD_GAUNTLET, ItemType.DESTRUCTION_CLOAK, ItemType.ANNIHILATION_CLOAK,
                ItemType.THE_PRIMORDIAL, ItemType.VENGEFUL_MONARCH_GLOVES, ItemType.MAGMA_LORD_GAUNTLET,
                ItemType.THUNDERBOLT_NECKLACE, ItemType.ANCIENT_CLOAK, ItemType.TERA_SHELL_NECKLACE)) {
            SkyBlockItem item = new SkyBlockItem(type);
            assertTrue(item.hasComponent(CraftableComponent.class), type.name());
            assertTrue(item.getComponent(StandardItemComponent.class).getType().isEquipment(), type.name());
        }
    }
}
