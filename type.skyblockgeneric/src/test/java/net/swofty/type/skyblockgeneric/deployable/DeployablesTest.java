package net.swofty.type.skyblockgeneric.deployable;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld.TestPlayer;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static net.swofty.type.skyblockgeneric.potion.BuffTestWorld.stat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeployablesTest {
    private HypixelTypeLoader originalTypeLoader;
    private InstanceContainer instance;
    private TestPlayer owner;
    private TestPlayer friend;
    private TestPlayer stranger;

    @BeforeAll
    static void initialize() throws Exception {
        BuffTestWorld.initialize();
    }

    @BeforeEach
    void join() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_CRIMSON_ISLE);
        instance = BuffTestWorld.instance(() -> Set.of(owner, friend, stranger));
        instance.loadChunk(0, 0).join();
        owner = BuffTestWorld.player(instance, new Pos(4, 40, 4));
        friend = BuffTestWorld.player(instance, new Pos(8, 40, 4));
        stranger = BuffTestWorld.player(instance, new Pos(60, 40, 4));
    }

    @AfterEach
    void leave() {
        instance.getEntities().stream().filter(DeployedOrb.class::isInstance).forEach(Entity::remove);
        for (TestPlayer player : Set.of(owner, friend, stranger)) PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @ParameterizedTest
    @EnumSource(Deployable.class)
    void everyDeployableIsAnItemWithItsAbilityAndRequirement(Deployable deployable) {
        SkyBlockItem item = new SkyBlockItem(deployable.item());
        RegisteredAbility ability = item.getComponent(AbilityComponent.class)
                .getAbility(RegisteredAbility.AbilityActivation.RIGHT_CLICK);
        assertNotNull(ability);
        assertTrue(item.hasComponent(ItemRequirementsComponent.class));
        if (deployable.isMining()) return; // made in the Forge
        assertTrue(item.hasComponent(CraftableComponent.class));
        assertFalse(item.getComponent(CraftableComponent.class).getRecipes().isEmpty());
    }

    @Test
    void anOrbCostsHalfTheManaAndFiftyVitality() {
        RegisteredAbility ability = new DeployAbility(Deployable.PLASMAFLUX_POWER_ORB);
        SkyBlockItem item = new SkyBlockItem(ItemType.PLASMAFLUX_POWER_ORB);
        float maxMana = owner.getMaxMana();
        owner.setMana(maxMana / 2 - 5);
        assertFalse(ability.execute(owner, item));
        owner.setMana(maxMana);
        assertTrue(ability.execute(owner, item));
        assertEquals(maxMana / 2, owner.getMana(), 1);
        assertEquals(50, owner.getVitality(), 0.01);
    }

    @Test
    void theWispCostsOnlyManaAndYieldsToPowerOrbs() {
        RegisteredAbility ability = new DeployAbility(Deployable.WILL_O_WISP);
        double miningSpeed = stat(owner, ItemStatistic.MINING_SPEED);
        double spread = stat(owner, ItemStatistic.GEMSTONE_SPREAD);
        float maxMana = owner.getMaxMana();
        owner.setMana(maxMana);
        double vitality = owner.getVitality();
        owner.setHealth(10);

        assertTrue(ability.execute(owner, new SkyBlockItem(ItemType.WILL_O_WISP)));
        Deployables.second();

        assertEquals(maxMana / 2, owner.getMana(), 1);
        assertEquals(vitality, owner.getVitality(), 0.01);
        assertEquals(10, owner.getHealth(), 0.01);
        assertEquals(miningSpeed + 100, stat(owner, ItemStatistic.MINING_SPEED), 0.01);
        assertEquals(spread + 2.5, stat(owner, ItemStatistic.GEMSTONE_SPREAD), 0.01);

        Deployables.deploy(friend, Deployable.RADIANT_POWER_ORB, false);
        assertEquals(miningSpeed, stat(owner, ItemStatistic.MINING_SPEED), 0.01);
    }

    @Test
    void onlyTheLastDeployableOfAnOwnerStands() {
        Deployables.deploy(owner, Deployable.OVERFLUX_POWER_ORB, false);
        Deployables.deploy(owner, Deployable.RADIANT_POWER_ORB, false);
        assertEquals(1, instance.getEntities().stream().filter(DeployedOrb.class::isInstance).count());
    }

    @Test
    void anOrbReadsItsNameAndSecondsAndEndsAfterAMinute() {
        DeployedOrb orb = new DeployedOrb(owner, Deployable.PLASMAFLUX_POWER_ORB, false);
        orb.setInstance(instance, orb.startPosition()).join();
        assertTrue(name(orb).contains("Plasmaflux") && name(orb).contains("60s"), name(orb));
        for (int second = 1; second < 60; second++) assertTrue(orb.countDown());
        assertFalse(orb.countDown());
    }

    @Test
    void theBestDeployableInReachCountsAndHeals() {
        double strength = stat(owner, ItemStatistic.STRENGTH);
        double regeneration = stat(owner, ItemStatistic.HEALTH_REGENERATION);
        Deployables.deploy(owner, Deployable.RADIANT_POWER_ORB, false);
        Deployables.deploy(friend, Deployable.PLASMAFLUX_POWER_ORB, false);
        assertEquals(strength + 35, stat(owner, ItemStatistic.STRENGTH), 0.01);
        assertEquals(regeneration + 125, stat(owner, ItemStatistic.HEALTH_REGENERATION), 0.01);
        assertEquals(1.25, Deployables.manaRegeneration(owner));

        owner.setHealth(10);
        friend.setHealth(10);
        Deployables.second();
        assertEquals(40, owner.getHealth(), 0.01, "others are healed half");
        assertEquals(70, friend.getHealth(), 0.01);
        assertEquals(strength, stat(stranger, ItemStatistic.STRENGTH), 0.01, "out of range");
    }

    @Test
    void aJalapenoBookAddsCritsToTheBuff() {
        double critDamage = stat(owner, ItemStatistic.CRITICAL_DAMAGE);
        double critChance = stat(owner, ItemStatistic.CRITICAL_CHANCE);
        double strength = stat(owner, ItemStatistic.STRENGTH);
        Deployables.deploy(friend, Deployable.PLASMAFLUX_POWER_ORB, false);
        Deployables.deploy(owner, Deployable.PLASMAFLUX_POWER_ORB, true);

        assertEquals(critDamage + 5, stat(owner, ItemStatistic.CRITICAL_DAMAGE), 0.01);
        assertEquals(critChance + 1, stat(owner, ItemStatistic.CRITICAL_CHANCE), 0.01);
        assertEquals(strength + 35, stat(owner, ItemStatistic.STRENGTH), 0.01);
    }

    @Test
    void theSosFlareProtectsAgainstTrueDamageAndHealsOnTheCrimsonIsle() {
        double burn = owner.reduceTrueDamage(955);
        Deployables.deploy(owner, Deployable.SOS_FLARE, false);
        assertEquals(burn, owner.reduceTrueDamage(955) * 1.3, 0.5);
        owner.setHealth(10);
        Deployables.second();
        assertEquals(60, owner.getHealth(), 0.01);
        BuffTestWorld.enter(ServerType.SKYBLOCK_HUB);
        Deployables.second();
        assertEquals(60, owner.getHealth(), 0.01);
    }

    private static String name(DeployedOrb orb) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(orb.get(net.minestom.server.component.DataComponents.CUSTOM_NAME));
    }
}
