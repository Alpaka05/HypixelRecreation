package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.debuff.FireAspectDebuff;
import net.swofty.type.skyblockgeneric.enchantment.debuff.VenomousDebuff;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CombatEnchantmentTest {
    private static final float MOB_HEALTH = 1_500_000;
    private TestPlayer player;
    private SlayerMinionMob mob;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createFight() {
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        mob = SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Minion", 100, EntityType.SPIDER, (int) MOB_HEALTH, 100, 100, List.of(MobType.ARTHROPOD)));
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        mob.remove();
    }

    @Test
    void sharpnessMultipliesTheWeaponDamage() {
        ItemStatistics weapon = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, 1000D).build();

        ItemStatistics enchanted = ItemStatistics.add(weapon, new EnchantmentSharpness().getStatistics(5));

        assertEquals(1300, enchanted.getOverall(ItemStatistic.DAMAGE), 0.001);
    }

    @Test
    void additiveBonusesAddUpBeforeTheyMultiply() {
        ItemStatistics weapon = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, 1000D).build();
        ItemStatistics total = ItemStatistics.add(ItemStatistics.add(weapon, new EnchantmentSharpness().getStatistics(5)),
                new EnchantmentBaneOfArthropods().getStatisticsOnDamage(player, mob, 5));

        assertEquals(1600, total.getOverall(ItemStatistic.DAMAGE), 0.001);
    }

    @Test
    void executeAndProsecuteFollowTheRealHealthOfStrongMobs() {
        mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, MOB_HEALTH * 0.6F));

        assertEquals(60 * 1.25, percent(new EnchantmentExecute(), 6), 0.01);
        assertEquals(40 * 1.0, percent(new EnchantmentProsecute(), 6), 0.01);
    }

    @Test
    void giantKillerIsCappedAgainstHugeMobs() {
        assertEquals(65, percent(new EnchantmentGiantKiller(), 7), 0.01);
    }

    @Test
    void firstStrikeOnlyEndsOnceTheHitLanded() {
        assertEquals(125, percent(new EnchantmentFirstStrike(), 5), 0.01);
        assertEquals(125, percent(new EnchantmentFirstStrike(), 5), 0.01);

        mob.recordHit(player.getUuid());

        assertEquals(0, percent(new EnchantmentFirstStrike(), 5), 0.01);
    }

    @Test
    void tripleStrikeBoostsThreeHits() {
        for (int hit = 0; hit < 3; hit++) {
            assertEquals(50, percent(new EnchantmentTripleStrike(), 5), 0.01);
            mob.recordHit(player.getUuid());
        }

        assertEquals(0, percent(new EnchantmentTripleStrike(), 5), 0.01);
    }

    @Test
    void snipeScalesWithTheDistance() {
        player.standAt = new Pos(0, 0, 25);

        assertEquals(8, percent(new EnchantmentSnipe(), 4), 0.01);
    }

    @Test
    void venomousGivesTheMobItsFullSpeedBack() {
        double speed = mob.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();

        VenomousDebuff.applyVenomous(player, mob, 1, 1);
        assertEquals(speed * 0.98, mob.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue(), 0.0001);
        VenomousDebuff.applyVenomous(player, mob, 1, 7);
        assertEquals(speed * 0.8, mob.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue(), 0.0001);
        VenomousDebuff.resetMobSpeed(mob);

        assertEquals(speed, mob.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue(), 0.0001);
    }

    @Test
    void lowScavengerLevelsStillPay() {
        assertEquals(30, EnchantmentScavenger.coinsFor(1, 100));
        assertEquals(150, EnchantmentScavenger.coinsFor(5, 100));
        assertEquals(180, EnchantmentScavenger.coinsFor(6, 100));
    }

    @Test
    void sharpnessSevenIsWorthSixtyFivePercent() {
        ItemStatistics weapon = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, 1000D).build();

        assertEquals(1650, ItemStatistics.add(weapon, new EnchantmentSharpness().getStatistics(7))
                .getOverall(ItemStatistic.DAMAGE), 0.001);
    }

    @Test
    void smolderingAndPyroclasmOnlyHitTheirMobType() {
        assertEquals(0, percent(new EnchantmentSmoldering(), 6), 0.01);
        SlayerMinionMob blaze = SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Blaze", 100, EntityType.BLAZE, 1_000, 100, 100, List.of(MobType.INFERNAL, MobType.MAGMATIC)));

        assertEquals(40, additivePercent(new EnchantmentSmoldering().getStatisticsOnDamage(player, blaze, 6)), 0.01);
        assertEquals(80, additivePercent(new EnchantmentPyroclasm().getStatisticsOnDamage(player, blaze, 6)), 0.01);
        blaze.remove();
    }

    @Test
    void drainRestoresVitalityAtMostOncePerSecond() {
        player.spendVitality(50);
        float before = player.getVitality();

        new EnchantmentDrain().onDamageDealt(player, mob, 100, 5);
        new EnchantmentDrain().onDamageDealt(player, mob, 100, 5);

        assertEquals(before + 2.5F, player.getVitality(), 0.001);
    }

    @Test
    void championPaysOnTheSecondHitOnly() {
        double coins = player.getCoins();
        EnchantmentChampion champion = new EnchantmentChampion();
        for (int hit = 0; hit < 3; hit++) {
            mob.recordHit(player.getUuid());
            champion.onDamageDealt(player, mob, 100, 1);
        }

        assertEquals(coins + 1.4, player.getCoins(), 0.001);
        assertEquals(7, player.getExperience());
    }

    @Test
    void hittingABurningMobAgainDoesNotStopTheFire() {
        for (int tick = 0; tick < 60; tick++) {
            if (tick % 10 == 0) FireAspectDebuff.ignite(player, mob, 100, 4);
            mob.scheduler().processTick();
        }

        assertEquals(MOB_HEALTH - 300, mob.getHealth(), 1);
    }

    private double percent(EventBasedEnchant enchantment, int level) {
        return additivePercent(enchantment.getStatisticsOnDamage(player, mob, level));
    }

    private static double additivePercent(ItemStatistics statistics) {
        return (statistics.getAdditive(ItemStatistic.DAMAGE) - 1) * 100;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                return ItemStatistic.getOfAllBaseValues();
            }
        };
        private Pos standAt = Pos.ZERO;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "EnchantTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public Pos getPosition() {
            return standAt == null ? Pos.ZERO : standAt;
        }
    }
}
