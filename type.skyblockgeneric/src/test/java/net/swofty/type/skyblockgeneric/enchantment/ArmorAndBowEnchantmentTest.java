package net.swofty.type.skyblockgeneric.enchantment;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import java.util.HashMap;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentHecatomb;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentOverload;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentPunch;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentToxophilite;
import net.swofty.type.skyblockgeneric.entity.ArrowEntityImpl;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.event.value.events.RegenerationValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.events.TransylvanianRegenerationEvent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmorAndBowEnchantmentTest {
    private static final List<PlayerItemOrigin> ARMOR = List.of(PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE,
            PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS);

    private final List<SlayerMinionMob> mobs = new ArrayList<>();
    private InstanceContainer instance;
    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void setUp() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) instance.loadChunk(x, z).join();
        player = new TestPlayer(instance);
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner the data is not written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanUp() {
        mobs.forEach(SlayerMinionMob::remove);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void everyLevelHasADescriptionACostAndConsistentConflicts() {
        for (EnchantmentType type : EnchantmentType.values()) {
            if (type.ordinal() < EnchantmentType.REJUVENATE.ordinal()) continue;
            var levels = type.getEnch().getLevelsToApply(player);
            for (int level = levels.minimumLevel(); level <= levels.maximumLevel(); level++) {
                assertFalse(type.getDescription(level, player).isBlank(), type + " " + level);
                assertTrue(type.getApplyCost(level, player) >= 0, type + " " + level);
                type.getEnch().getStatistics(level);
            }
            if (type.getEnch() instanceof EnchFromTable table) {
                assertEquals(1, table.getLevelsFromTableToApply(player).minimumLevel(), type.name());
            }
            for (EnchantmentType other : ((ConflictingEnch) type.getEnch()).getConflictingEnchantments()) {
                assertTrue(((ConflictingEnch) other.getEnch()).getConflictingEnchantments().contains(type), type + " / " + other);
            }
        }
    }

    @Test
    void protectionAndGrowthReachTheFinalStatistics() {
        double defense = stat(ItemStatistic.DEFENSE);
        double health = stat(ItemStatistic.HEALTH);

        ARMOR.forEach(slot -> wear(slot, EnchantmentType.PROTECTION, 7));
        assertEquals(defense + 4 * 30, stat(ItemStatistic.DEFENSE), 0.001);

        ARMOR.forEach(slot -> wear(slot, EnchantmentType.GROWTH, 7));
        assertEquals(health + 4 * 105, stat(ItemStatistic.HEALTH), 0.001);
    }

    @Test
    void respiteStopsInCombat() {
        double regeneration = stat(ItemStatistic.HEALTH_REGENERATION);
        wear(PlayerItemOrigin.HELMET, EnchantmentType.RESPITE, 5);
        assertEquals(regeneration + 15, stat(ItemStatistic.HEALTH_REGENERATION), 0.001);

        player.enterCombat();
        assertEquals(regeneration, stat(ItemStatistic.HEALTH_REGENERATION), 0.001);
    }

    @Test
    void usedVitalityIsConvertedPerPieceUpToTheCap() {
        double strength = stat(ItemStatistic.STRENGTH);
        double defense = stat(ItemStatistic.DEFENSE);
        wear(PlayerItemOrigin.HELMET, EnchantmentType.STRONG_VITALITY, 10);
        wear(PlayerItemOrigin.BOOTS, EnchantmentType.HARDENED_VITALITY, 10);

        player.spendVitality(50);
        assertEquals(strength + 10, stat(ItemStatistic.STRENGTH), 0.001);
        assertEquals(defense + 20, stat(ItemStatistic.DEFENSE), 0.001);

        player.spendVitality(50);
        assertEquals(strength + 20, stat(ItemStatistic.STRENGTH), 0.001);
        assertEquals(defense + 25, stat(ItemStatistic.DEFENSE), 0.001);
    }

    @Test
    void vampiricVitalityHeals() {
        player.health = 50;
        ARMOR.forEach(slot -> wear(slot, EnchantmentType.VAMPIRIC_VITALITY, 10));

        player.spendVitality(10);

        assertEquals(90, player.healedTo, 0.001);
    }

    @Test
    void equipmentEnchantmentsCount() {
        double health = stat(ItemStatistic.HEALTH);
        double fortune = stat(ItemStatistic.FARMING_FORTUNE);
        SkyBlockItem necklace = enchanted(EnchantmentType.PROSPERITY, 5);
        necklace.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.GREEN_THUMB, 5));
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue()
                .setNecklace(necklace.toUnderstandable());
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class).getValue()
                .getServedUniqueVisitors().addAll(List.of("jacob", "anita", "spaceman"));

        assertEquals(health + 15, stat(ItemStatistic.HEALTH), 0.001);
        assertEquals(fortune + 0.5, stat(ItemStatistic.FARMING_FORTUNE), 0.001);
    }

    @Test
    void blastAndFireProtectionOnlyWorkAgainstTheirDamage() {
        ARMOR.forEach(slot -> wear(slot, EnchantmentType.BLAST_PROTECTION, 5));
        double defense = stat(ItemStatistic.DEFENSE);
        float reduced = ArmorEnchantments.reduceEnvironmentalDamage(player, new Damage(DamageType.EXPLOSION, null, null, null, 700));
        assertEquals(700 * (100 + defense) / (700 + defense), reduced, 0.01);
        assertEquals(700, ArmorEnchantments.reduceEnvironmentalDamage(player, new Damage(DamageType.FALL, null, null, null, 700)));

        ARMOR.forEach(slot -> wear(slot, EnchantmentType.FIRE_PROTECTION, 7));
        assertEquals(700, ArmorEnchantments.reduceEnvironmentalDamage(player, new Damage(DamageType.EXPLOSION, null, null, null, 700)));
        assertTrue(ArmorEnchantments.reduceEnvironmentalDamage(player, new Damage(DamageType.LAVA, null, null, null, 700)) < 700);
    }

    @Test
    void projectileProtectionOnlyCountsAgainstProjectiles() {
        SlayerMinionMob mob = spawnMob(3);
        ARMOR.forEach(slot -> wear(slot, EnchantmentType.PROJECTILE_PROTECTION, 7));

        assertEquals(4 * 49, ArmorEnchantments.bonusDefense(player, mob, 100, true), 0.001);
        assertEquals(0, ArmorEnchantments.bonusDefense(player, mob, 100, false), 0.001);
    }

    @Test
    void counterStrikeOnlyAnswersTheFirstHitOfAnEnemy() {
        SlayerMinionMob mob = spawnMob(3);
        double defense = stat(ItemStatistic.DEFENSE);
        wear(PlayerItemOrigin.CHESTPLATE, EnchantmentType.COUNTER_STRIKE, 5);

        player.damage(new EntityDamage(mob, 1));

        assertEquals(defense + 10, stat(ItemStatistic.DEFENSE), 0.001);
        assertTrue(player.isInCombat());
    }

    @Test
    void thornsAndReflectionHurtTheAttacker() {
        SlayerMinionMob mob = spawnMob(3);
        ARMOR.forEach(slot -> wear(slot, EnchantmentType.THORNS, 3));
        float full = mob.getHealth();
        for (int hit = 0; hit < 40; hit++) ArmorEnchantments.onDamagedByMob(player, mob, 100);
        assertTrue(mob.getHealth() < full);

        SlayerMinionMob archer = spawnMob(4);
        wear(PlayerItemOrigin.CHESTPLATE, EnchantmentType.REFLECTION, 5);
        float before = archer.getHealth();
        ArmorEnchantments.onDamagedByArrow(player, archer);
        assertEquals(stat(ItemStatistic.INTELLIGENCE) * 30, before - archer.getHealth(), 0.5);
    }

    @Test
    void transylvanianHealsPerNearbyEnemy() {
        spawnMob(3);
        spawnMob(5);
        wear(PlayerItemOrigin.HELMET, EnchantmentType.TRANSYLVANIAN, 5);
        RegenerationValueUpdateEvent event = new RegenerationValueUpdateEvent(player, 1F);

        new TransylvanianRegenerationEvent().run(event);

        assertEquals(1 + 2 * 4, ((Number) event.getValue()).floatValue(), 0.001);
    }

    @Test
    void depthStriderAndAquaAffinitySetTheVanillaAttributes() {
        wear(PlayerItemOrigin.BOOTS, EnchantmentType.DEPTH_STRIDER, 3);
        wear(PlayerItemOrigin.HELMET, EnchantmentType.AQUA_AFFINITY, 1);
        ArmorEnchantments.updateWaterAttributes(player);
        assertEquals(1, player.getAttribute(Attribute.WATER_MOVEMENT_EFFICIENCY).getBaseValue());
        assertEquals(1, player.getAttribute(Attribute.SUBMERGED_MINING_SPEED).getBaseValue());

        PlayerItemOrigin.clearCache(player.getUuid());
        ArmorEnchantments.updateWaterAttributes(player);
        assertEquals(0, player.getAttribute(Attribute.WATER_MOVEMENT_EFFICIENCY).getBaseValue());
    }

    @Test
    void piercingArrowsHitEveryMobOnceAndTheLaterOnesForAQuarter() {
        spawnMob(3);
        spawnMob(5);
        List<Double> multipliers = new ArrayList<>();
        ArrowEntityImpl arrow = new ArrowEntityImpl(player, new SkyBlockItem(ItemType.FLINT_ARROW));
        arrow.setPiercing(true);
        var listener = net.minestom.server.event.EventListener.of(
                net.minestom.server.event.entity.projectile.ProjectileCollideWithEntityEvent.class, event -> {
                    if (event.getEntity() == arrow) multipliers.add(arrow.getDamageMultiplier().applyAsDouble(mobs.getFirst()));
                });
        MinecraftServer.getGlobalEventHandler().addListener(listener);
        try {
            arrow.setInstance(instance, new Pos(0.5, 41, 0.5)).join();
            arrow.setNoGravity(true);
            arrow.setVelocity(new Vec(0, 0, 20));
            for (int tick = 0; tick < 12 && !arrow.isRemoved(); tick++) arrow.tick(tick * 50L);
        } finally {
            MinecraftServer.getGlobalEventHandler().removeListener(listener);
            arrow.remove();
        }

        assertEquals(List.of(1D, 0.25), multipliers);
    }

    @Test
    void powerRaisesTheWeaponDamage() {
        player.setItemInMainHand(new SkyBlockItem(ItemType.BOW).getItemStack());
        double plain = stat(ItemStatistic.DAMAGE);
        player.setItemInMainHand(enchanted(ItemType.BOW, EnchantmentType.POWER, 7).getItemStack());

        assertTrue(plain > 0);
        assertEquals(1.65, stat(ItemStatistic.DAMAGE) / plain, 0.001);
    }

    @Test
    void punchPushesTheMobFurtherWithEveryLevel() {
        SlayerMinionMob first = spawnMob(3);
        SlayerMinionMob second = spawnMob(5);

        new EnchantmentPunch().onDamageDealt(player, first, 100, 1);
        new EnchantmentPunch().onDamageDealt(player, second, 100, 2);

        assertTrue(first.getVelocity().withY(0).length() > 0);
        assertTrue(second.getVelocity().withY(0).length() > first.getVelocity().withY(0).length());
    }

    @Test
    void overloadOnlyTriggersAboveFullCriticalChance() {
        assertEquals(1, EnchantmentOverload.megaCriticalMultiplier(5, 100));
        assertEquals(1.5, EnchantmentOverload.megaCriticalMultiplier(5, 200));
    }

    @Test
    void stackingEnchantmentsGrowAtTheirThresholds() {
        assertEquals(1, new EnchantmentToxophilite().levelFor(49_999));
        assertEquals(2, new EnchantmentToxophilite().levelFor(50_000));
        assertEquals(10, new EnchantmentToxophilite().levelFor(9_000_000));
        assertEquals(1, new EnchantmentHecatomb().levelFor(1));
        assertEquals(10, new EnchantmentHecatomb().levelFor(100));
    }

    private double stat(ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    private void wear(PlayerItemOrigin slot, EnchantmentType type, int level) {
        PlayerItemOrigin.getFromCache(player.getUuid()).put(slot, enchanted(type, level));
    }

    private static SkyBlockItem enchanted(EnchantmentType type, int level) {
        return enchanted(ItemType.STICK, type, level);
    }

    private static SkyBlockItem enchanted(ItemType item, EnchantmentType type, int level) {
        SkyBlockItem enchanted = new SkyBlockItem(item);
        enchanted.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, level));
        return enchanted;
    }

    private SlayerMinionMob spawnMob(double z) {
        SlayerMinionMob mob = SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Minion", 100, EntityType.ZOMBIE, 1_500_000, 100, 100, List.of(MobType.UNDEAD)));
        mob.setNoGravity(true);
        mob.setInstance(instance, new Pos(0.5, 40, z)).join();
        mobs.add(mob);
        return mob;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        /** Everything a player wears and holds; the other sources need configuration files unit tests do not load. */
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                ItemStatistics total = ItemStatistic.getOfAllBaseValues();
                total = ItemStatistics.add(total, allArmorStatistics(causer, enemy));
                total = ItemStatistics.add(total, equipmentStatistics(causer, enemy));
                total = ItemStatistics.add(total, mainHandStatistics(causer, enemy));
                for (TemporaryStatistic effect : getDisplayableActiveEffects()) {
                    total = ItemStatistics.add(total, effect.getStatistics());
                }
                return total;
            }
        };
        private final InstanceContainer world;
        private float healedTo;

        private TestPlayer(InstanceContainer world) {
            super(new GameProfile(UUID.randomUUID(), "ArmorTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.world = world;
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Double getRaw(SkillCategories category) {
                    return 0D;
                }

                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return category == SkillCategories.ENCHANTING ? 60 : 0;
                }

                @Override
                public void increase(SkyBlockPlayer player, SkillCategories category, Double value, double bonusWisdom,
                                     SkyBlockMob source) {
                }
            };
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public net.minestom.server.instance.Instance getInstance() {
            return world;
        }

        @Override
        public Pos getPosition() {
            return new Pos(0.5, 40, 0.5);
        }

        @Override
        public void setHealth(float health) {
            healedTo = health;
        }
    }
}
