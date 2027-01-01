package net.swofty.type.skyblockgeneric.hunting;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobCrimsonBlaze;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.island.MobCow;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AttributeEffectTest {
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
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_CRIMSON_ISLE);
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        player = new EquipmentTestPlayer(instance);
    }

    @AfterEach
    void cleanup() {
        player.forget();
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    private void max(String id) {
        player.getHuntingData().getSyphoned().put(id, AttributeRegistry.get(id).rarity().cumulativeForLevel(10));
    }

    @Test
    void resistancesOnlyCountAgainstTheirMobs() {
        double defense = player.stat(ItemStatistic.DEFENSE);
        max("C30");

        assertEquals(defense, player.stat(ItemStatistic.DEFENSE), 1e-6);
        assertEquals(40, AttributeEffectService.resistanceDefense(player.getHuntingData(), new MobCrimsonBlaze()), 1e-6);
        assertEquals(0, AttributeEffectService.resistanceDefense(player.getHuntingData(), new MobCow()), 1e-6);

        max("E6");
        assertEquals(48, AttributeEffectService.resistanceDefense(player.getHuntingData(), new MobCrimsonBlaze()), 1e-6);
    }

    @Test
    void tuningBoxGrantsATuningPointPerLevel() {
        int points = player.getTuningPoints();
        max("L25");
        assertEquals(points + 10, player.getTuningPoints());
    }

    @Test
    void shellNegatesKnockback() {
        player.takeKnockback(1, 1, 0);
        assertNotEquals(Vec.ZERO, player.getVelocity());

        player.setVelocity(Vec.ZERO);
        max("E26");
        for (int hit = 0; hit < 50; hit++) player.takeKnockback(1, 1, 0);
        assertEquals(Vec.ZERO, player.getVelocity());
    }

    @Test
    void rulersAndWarriorAddUp() {
        max("E18");
        max("E27");

        assertEquals(55, AttributeEffectService.additiveDamage(player.getHuntingData(), new MobCrimsonBlaze(), false), 1e-6);
        assertEquals(25, AttributeEffectService.additiveDamage(player.getHuntingData(), new MobCow(), false), 1e-6);
        assertEquals(30, AttributeEffectService.additiveDamage(player.getHuntingData(), new MobCrimsonBlaze(), true), 1e-6);
    }

    @Test
    void globalAttributesReachTheStatistics() {
        double vitality = player.stat(ItemStatistic.VITALITY);
        double trueDefense = player.stat(ItemStatistic.TRUE_DEFENSE);
        double wisdom = player.stat(ItemStatistic.COMBAT_WISDOM);
        double regeneration = player.stat(ItemStatistic.HEALTH_REGENERATION);
        List.of("L15", "E33", "L33", "L23").forEach(this::max);

        assertEquals(vitality + 10, player.stat(ItemStatistic.VITALITY), 1e-6);
        assertEquals(trueDefense + 10, player.stat(ItemStatistic.TRUE_DEFENSE), 1e-6);
        assertEquals(wisdom + 10, player.stat(ItemStatistic.COMBAT_WISDOM), 1e-6);
        assertEquals(regeneration + 12.5, player.stat(ItemStatistic.HEALTH_REGENERATION), 1e-6);
    }

    @Test
    void unlimitedAttributesRaiseTheWholeStatistic() {
        max("U3");
        double strength = player.stat(ItemStatistic.STRENGTH);
        max("L36");
        assertEquals(strength * 1.01, player.stat(ItemStatistic.STRENGTH), 1e-6);
        max("L42");
        assertEquals(strength * 1.015, player.stat(ItemStatistic.STRENGTH), 1e-6);
    }

    @Test
    void magicFindAttributesNeedTheRightMob() {
        max("C6");
        max("R62");
        double magicFind = player.stat(ItemStatistic.MAGIC_FIND);
        assertEquals(magicFind, player.getStatistics().allStatistics(player, new MobCow()).getOverall(ItemStatistic.MAGIC_FIND), 1e-6);
        assertEquals(40, AttributeEffectService.resistanceDefense(player.getHuntingData(), new MobCow()), 1e-6);
    }

    @Test
    void dominanceAndLifelineDependOnHealth() {
        max("E57");
        max("R36");
        MobCow cow = new MobCow();
        player.setHealth(player.getMaxHealth());
        assertEquals(15, AttributeCombat.additiveDamage(player, cow), 1e-6);

        player.setHealth(player.getMaxHealth() / 2);
        assertEquals(0, AttributeCombat.additiveDamage(player, cow), 1e-6);

        player.setHealth(player.getMaxHealth() * 0.1F);
        assertEquals(25, AttributeCombat.additiveDamage(player, cow), 1e-6);
        ItemStatistics statistics = ItemStatistics.builder().withBase(ItemStatistic.HEALTH, (double) player.getMaxHealth())
                .withBase(ItemStatistic.DEFENSE, 400D).build();
        assertEquals(100, AttributeCombat.lifelineDefense(player, statistics), 1e-6);
    }

    @Test
    void breezeAndPaybackFollowTheLastDamage() {
        max("R39");
        max("L14");
        assertEquals(90, AttributeCombat.modifyManaCost(player, 100));

        AttributeCombat.onDamaged(player);

        assertEquals(100, AttributeCombat.modifyManaCost(player, 100));
        assertEquals(20, AttributeCombat.additiveDamage(player, new MobCow()), 1e-6);
        AttributeCombat.onHit(player);
        assertEquals(0, AttributeCombat.additiveDamage(player, new MobCow()), 1e-6);
    }
}
