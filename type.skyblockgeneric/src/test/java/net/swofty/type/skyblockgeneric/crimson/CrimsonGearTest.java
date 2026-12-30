package net.swofty.type.skyblockgeneric.crimson;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.set.effects.BerserkerBerserkEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonGearTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private HypixelTypeLoader originalTypeLoader;
    private Instance instance;
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("crimson.yml", "armor/crimson.yml", "armor/berserker.yml", "armor/rampart.yml",
                "armor/magma_lord.yml", "armor/rekindled_ember.yml", "armor/thunder.yml", "armor/trophy_hunter.yml")) {
            for (Map<String, Object> config : (List<Map<String, Object>>) YamlFileUtils.loadYaml(ITEMS.resolve(file).toFile()).get("items")) {
                ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(config);
                assertNotNull(item, String.valueOf(config.get("id")));
                if (!file.startsWith("armor/")) continue;
                assertTrue(item.hasComponent(UpgradesComponent.class), config.get("id") + " has no stars");
                assertTrue(item.hasComponent(ItemRequirementsComponent.class), config.get("id") + " has no requirements");
            }
        }
    }

    @BeforeEach
    void enterTheIsland() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        visit(ServerType.SKYBLOCK_CRIMSON_ISLE);
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        player = new TestPlayer(instance);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void leave() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void kuudraArmorNeedsTheCompletionOfItsTier() {
        wearCrimson("INFERNAL_", 0);
        assertEquals(0, armor(ItemStatistic.HEALTH));

        KuudraTier.FIERY.addCompletion(player);
        assertEquals(0, armor(ItemStatistic.HEALTH));
        for (int i = 0; i < 10; i++) hitWith(SetHitType.MELEE);
        assertEquals(0, armor(ItemStatistic.SWING_RANGE));

        KuudraTier.INFERNAL.addCompletion(player);
        assertEquals(403 + 580 + 517 + 328, armor(ItemStatistic.HEALTH), 0.01);

        player.combatLevel = 41;
        assertEquals(0, armor(ItemStatistic.HEALTH));
    }

    @Test
    void aHigherCompletionUnlocksLowerTiersAndIsReadBackFromJson() {
        KuudraTier.BURNING.addCompletion(player);
        var datapoint = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.KUUDRA_COMPLETIONS, DatapointMapStringLong.class);
        datapoint.setValue(datapoint.getSerializer().deserialize(datapoint.getSerializer().serialize(datapoint.getValue())));
        KuudraTier.BURNING.addCompletion(player);

        assertTrue(KuudraTier.HOT.isCompletedBy(player));
        assertFalse(KuudraTier.FIERY.isCompletedBy(player));
        assertEquals("{BURNING=2}", datapoint.getValue().toString());
    }

    @Test
    void requirementsAreSpelledLikeOnHypixel() {
        ItemRequirementsComponent requirements = new SkyBlockItem(ItemType.CRIMSON_HELMET).getComponent(ItemRequirementsComponent.class);

        assertEquals(List.of("❣ Requires Combat Skill 22.", "❣ Requires Kuudra Basic Tier Completion."), requirements.getRequirements().stream()
                .map(requirement -> requirement.lore().plain()).toList());
    }

    @Test
    void starsAndDominusStacksReachTheFinalStatistics() {
        KuudraTier.INFERNAL.addCompletion(player);
        wearCrimson("INFERNAL_", 15);
        assertEquals((403 + 580 + 517 + 328) * 1.3, armor(ItemStatistic.HEALTH), 0.01);

        double damage = player.getStatistics().allArmorStatistics(player, null).getAdditive(ItemStatistic.DAMAGE);
        hitWith(SetHitType.MELEE);

        ItemStatistics stacked = player.getStatistics().allArmorStatistics(player, null);
        assertEquals(2, stacked.getOverall(ItemStatistic.FEROCITY), 0.001);
        assertEquals(0.1, stacked.getOverall(ItemStatistic.SWING_RANGE), 0.001);
        assertEquals(damage + 0.1, stacked.getAdditive(ItemStatistic.DAMAGE), 0.001);
    }

    @Test
    void berserkerHalvesHealthAndDefenseAndCheapensHealthCosts() {
        wear(ItemType.BERSERKER_HELMET, ItemType.BERSERKER_CHESTPLATE, ItemType.BERSERKER_LEGGINGS, ItemType.BERSERKER_BOOTS);

        ItemStatistics total = ItemStatistics.add(ItemStatistic.getOfAllBaseValues(),
                player.getStatistics().allArmorStatistics(player, null));
        assertEquals(50, total.getOverall(ItemStatistic.HEALTH), 0.01);
        assertEquals(170, total.getOverall(ItemStatistic.STRENGTH), 0.01);
        assertEquals(0.4, BerserkerBerserkEffect.healthCostMultiplier(player), 0.001);

        wear(ItemType.BERSERKER_HELMET, ItemType.BERSERKER_CHESTPLATE);
        assertEquals(0.8, BerserkerBerserkEffect.healthCostMultiplier(player), 0.001);
        wear(ItemType.BERSERKER_HELMET);
        assertEquals(1, BerserkerBerserkEffect.healthCostMultiplier(player), 0.001);
    }

    @Test
    void rampartIsStrongerOnTheCrimsonIsle() {
        wear(ItemType.RAMPART_HELMET, ItemType.RAMPART_CHESTPLATE, ItemType.RAMPART_LEGGINGS, ItemType.RAMPART_BOOTS);
        assertEquals(700, armor(ItemStatistic.HEALTH), 0.01);
        assertEquals(80, armor(ItemStatistic.STRENGTH), 0.01);
        assertEquals(60, armor(ItemStatistic.CRITICAL_DAMAGE), 0.01);

        visit(ServerType.SKYBLOCK_HUB);
        assertEquals(500, armor(ItemStatistic.HEALTH), 0.01);
        assertEquals(0, armor(ItemStatistic.STRENGTH), 0.01);
    }

    @Test
    void everyMagmaLordPieceFightsMagmaticMobs() {
        wear(ItemType.MAGMA_LORD_HELMET, ItemType.MAGMA_LORD_CHESTPLATE);
        SlayerMinionMob magmatic = mob(MobType.MAGMATIC);
        SlayerMinionMob spider = mob(MobType.ARTHROPOD);

        assertEquals(169, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, magmatic, 100), 0.01);
        assertEquals(72.25, ArmorSetEffectDispatcher.modifyIncomingDamage(player, magmatic, 100), 0.01);
        assertEquals(100, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, spider, 100), 0.01);
        assertEquals(2.5, player.getStatistics().allArmorStatistics(player, magmatic).getOverall(ItemStatistic.MAGIC_FIND), 0.01);
        assertEquals(0, player.getStatistics().allArmorStatistics(player, spider).getOverall(ItemStatistic.MAGIC_FIND), 0.01);
        assertEquals(9.5, armor(ItemStatistic.SEA_CREATURE_CHANCE), 0.01);

        player.fishingLevel = 44;
        assertEquals(100, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, magmatic, 100), 0.01);
    }

    @Test
    void essencePerksArePaidForAndTakeEffect() {
        Essence.CRIMSON.add(player, 1_549);
        assertTrue(EssencePerk.CRIMSON_TRAINING.upgrade(player));
        assertTrue(EssencePerk.CRIMSON_TRAINING.upgrade(player));
        assertFalse(EssencePerk.CRIMSON_TRAINING.upgrade(player));
        assertEquals(49, Essence.CRIMSON.get(player));
        assertEquals(5, EssencePerk.statistics(player).getOverall(ItemStatistic.COMBAT_WISDOM), 0.01);

        Essence.CRIMSON.add(player, 251);
        assertTrue(EssencePerk.HARENA_FORTUNA.upgrade(player));
        assertTrue(EssencePerk.HARENA_FORTUNA.upgrade(player));
        assertEquals(4, EssencePerk.miningFortune(player, MineableBlock.RED_SAND));
        assertEquals(0, EssencePerk.miningFortune(player, MineableBlock.MYCELIUM));

        visit(ServerType.SKYBLOCK_HUB);
        assertEquals(0, EssencePerk.statistics(player).getOverall(ItemStatistic.COMBAT_WISDOM), 0.01);
    }

    @Test
    void theMatriarchMakesThreePearlsADayAndThreeMorePerPerfume() {
        CrimsonIsleData data = new CrimsonIsleData();
        assertEquals(3, data.getAvailablePearls(1));
        for (int i = 0; i < 3; i++) data.collectPearl();
        assertEquals(0, data.getAvailablePearls(1));
        data.applyPerfume();
        assertEquals(3, data.getAvailablePearls(1));
        data.collectPearl();
        assertEquals(2, data.getAvailablePearls(1));
        assertEquals(3, data.getAvailablePearls(2));
        assertEquals(0, data.getPerfumesUsed());
    }

    @Test
    void perfumeOnlyWorksOnAnEmptyMatriarchAndFourTimesADay() {
        assertFalse(CrimsonIsleService.applyPerfume(player));
        for (int perfume = 0; perfume <= 4; perfume++) {
            while (CrimsonIsleService.getAvailablePearls(player) > 0) CrimsonIsleService.getData(player).collectPearl();
            assertEquals(perfume < 4, CrimsonIsleService.applyPerfume(player));
        }
    }

    private void wearCrimson(String tier, int stars) {
        wear(ItemType.valueOf(tier + "CRIMSON_HELMET"), ItemType.valueOf(tier + "CRIMSON_CHESTPLATE"),
                ItemType.valueOf(tier + "CRIMSON_LEGGINGS"), ItemType.valueOf(tier + "CRIMSON_BOOTS"));
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());
        for (PlayerItemOrigin origin : List.of(PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE,
                PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS)) {
            cache.get(origin).getAttributeHandler().setUpgradeLevel(stars);
        }
    }

    private void wear(ItemType... pieces) {
        player.setHelmet(ItemStack.AIR);
        player.setChestplate(ItemStack.AIR);
        player.setLeggings(ItemStack.AIR);
        player.setBoots(ItemStack.AIR);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerItemOrigin[] slots = {PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE, PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS};
        for (int i = 0; i < pieces.length; i++) {
            SkyBlockItem item = new SkyBlockItem(pieces[i]);
            slots[i].setStack(player, item.getItemStack());
            PlayerItemOrigin.getFromCache(player.getUuid()).put(slots[i], item);
        }
    }

    private double armor(ItemStatistic statistic) {
        return player.getStatistics().allArmorStatistics(player, null).getOverall(statistic);
    }

    private void hitWith(SetHitType type) {
        ArmorSetEffectDispatcher.onMobHit(player, mob(MobType.ARTHROPOD), 100, type);
    }

    private static SlayerMinionMob mob(MobType type) {
        return SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Minion", 100, EntityType.SPIDER, 1_000_000, 100, 100, List.of(type)));
    }

    private void visit(ServerType type) {
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? type : null));
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance instance;
        private final PlayerStatistics statistics = new PlayerStatistics(this);
        private int combatLevel = 60;
        private int fishingLevel = 60;

        private TestPlayer(Instance instance) {
            super(new GameProfile(UUID.randomUUID(), "CrimsonGear"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.instance = instance;
        }

        @Override
        public Instance getInstance() {
            return instance;
        }

        @Override
        public Pos getPosition() {
            return Pos.ZERO;
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return category == SkillCategories.FISHING ? fishingLevel : combatLevel;
                }
            };
        }
    }
}
