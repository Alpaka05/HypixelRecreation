package net.swofty.type.skyblockgeneric.item.handlers.necromancy;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeSouls;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeSouls.Soul;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobCrimsonBlaze;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NecromancyTest {
    private static final Soul GOON = new Soul("Goon", 1, "minecraft:zombie", 100_000, 1_000);
    private static final Soul WEAK = new Soul("Crypt Ghoul", 30, "minecraft:zombie", 10, 100);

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
        player.setItemInMainHand(new SkyBlockItem(ItemType.REAPER_SCYTHE).getItemStack());
    }

    @AfterEach
    void cleanup() {
        List.copyOf(Necromancy.raisedBy(player)).forEach(RaisedSoul::remove);
        player.forget();
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    private SkyBlockItem scythe() {
        return new SkyBlockItem(player.getItemInMainHand());
    }

    @Test
    void strongMonstersLeaveTheirSoulLessOftenAndCostMore() {
        assertEquals(70, Necromancy.soulChance(30));
        assertEquals(1, Necromancy.soulChance(100));
        assertEquals(1, Necromancy.soulChance(400));
        assertEquals(21, Necromancy.manaCost(List.of(GOON)));
        assertEquals(42, Necromancy.manaCost(List.of(GOON, GOON)));
    }

    @Test
    void theScytheStoresThreeSouls() {
        for (int soul = 0; soul < 3; soul++) assertTrue(Necromancy.absorb(player, GOON));
        assertFalse(Necromancy.absorb(player, GOON));
        assertEquals(List.of(GOON, GOON, GOON), scythe().getAttributeHandler().getSouls());

        player.setItemInMainHand(new SkyBlockItem(ItemType.ASPECT_OF_THE_END).getItemStack());
        assertFalse(Necromancy.absorb(player, GOON));
    }

    @Test
    void soulsSurviveSaving() {
        ItemAttributeSouls attribute = new ItemAttributeSouls();
        assertEquals(List.of(), attribute.loadFromString(attribute.saveIntoString()));
        attribute.setValue(List.of(GOON, WEAK));
        assertEquals(List.of(GOON, WEAK), attribute.loadFromString(attribute.saveIntoString()));
    }

    @Test
    void everySoulFightsOnceAndIsLostWhenItDies() {
        Necromancy.absorb(player, GOON);
        Necromancy.absorb(player, WEAK);
        assertTrue(Necromancy.summon(player, scythe()));
        assertEquals(2, Necromancy.raisedBy(player).size());
        assertFalse(Necromancy.summon(player, scythe()));

        MobCrimsonBlaze blaze = new MobCrimsonBlaze();
        blaze.setInstance(instance, player.getPosition()).join();
        float health = blaze.getHealth();
        RaisedSoul weak = Necromancy.raisedBy(player).get(1);
        weak.fight(blaze);

        assertTrue(blaze.getHealth() < health);
        assertTrue(weak.isRemoved());
        assertEquals(List.of(GOON), scythe().getAttributeHandler().getSouls());
        assertEquals(1, Necromancy.raisedBy(player).size());
        assertFalse(Necromancy.summon(player, scythe()));
    }
}
