package net.swofty.type.skyblockgeneric.item.handlers.reforge;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.commons.skyblock.item.reforge.ReforgeType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointDungeons;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.WaterSeaCreatures;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ReforgeTest {
    private static final Path CONFIGURATION = Path.of("../configuration/skyblock");
    private static final int STONES = 93;
    private static final int COMBAT_LEVEL = 24;

    private TestPlayer player;
    private HypixelTypeLoader originalTypeLoader;
    private ServerType server = ServerType.SKYBLOCK_HUB;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        ReforgeLoader.loadAllReforges(CONFIGURATION.resolve("reforges").toFile());
        List<Path> files;
        try (var paths = Files.walk(CONFIGURATION.resolve("items"))) {
            files = paths.filter(path -> path.toString().endsWith(".yml")).toList();
        }
        for (Path file : files) {
            Map<String, Object> root = YamlFileUtils.loadYaml(file.toFile());
            if (root == null || root.get("items") == null) continue;
            for (Map<String, Object> item : (List<Map<String, Object>>) root.get("items")) {
                if (isRelevant(item)) assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean isRelevant(Map<String, Object> item) {
        List<Map<String, Object>> components = (List<Map<String, Object>>) item.get("components");
        return components != null && components.stream().anyMatch(component ->
                Set.of("REFORGE_STONE", "STANDARD_ITEM", "REFORGABLE").contains(String.valueOf(component.get("id"))));
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? server : null));
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        HypixelConst.setTypeLoader(originalTypeLoader);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void everyStoneAppliesAKnownReforgeThatTheBlacksmithCannotRoll() {
        int stones = 0;
        for (ItemType type : ItemType.values()) {
            SkyBlockItem item = new SkyBlockItem(type);
            if (!item.hasComponent(ReforgeStoneComponent.class)) continue;
            stones++;
            ReforgeStoneComponent stone = item.getComponent(ReforgeStoneComponent.class);
            assertNotNull(stone.getReforge(), type.name());
            assertEquals(stone.getReforgeId(), stone.getReforge().getId(), type.name());
            assertFalse(stone.getReforge().isBlacksmith(), type.name());
            assertTrue(stone.getCost() >= 5_000, type.name());
            assertTrue(stone.getMiningLevel() >= 5, type.name());
        }
        assertEquals(STONES, stones);
    }

    @Test
    void theBlacksmithRollsOnlyBasicReforges() {
        assertEquals(Set.of("Gentle", "Odd Sword", "Fast", "Fair", "Epic", "Sharp", "Heroic", "Spicy", "Legendary"),
                ids(ReforgeType.SWORDS));
        assertEquals(Set.of("Deadly", "Fine", "Grand", "Hasty", "Neat", "Rapid", "Unreal", "Awkward", "Rich Bow"),
                ids(ReforgeType.BOWS));
        assertEquals(Set.of("Clean", "Fierce", "Heavy", "Light", "Mythic", "Pure", "Smart", "Titanic", "Wise"),
                ids(ReforgeType.ARMOR));
        assertEquals("Odd Bow", ReforgeLoader.getReforge("Odd", ReforgeType.BOWS).getId());
    }

    private static Set<String> ids(ReforgeType type) {
        return ReforgeLoader.getReforgesForType(type).stream().map(Reforge::getId).collect(Collectors.toSet());
    }

    @Test
    void theRecombobulatedRarityCounts() {
        SkyBlockItem sword = reforged(ItemType.ASPECT_OF_THE_DRAGON, "Fabled");
        hold(sword);
        double legendary = statistic(ItemStatistic.STRENGTH);
        sword.getAttributeHandler().setRecombobulated(true);
        hold(sword);

        assertEquals(legendary + 75 - 60, statistic(ItemStatistic.STRENGTH), 0.001);
    }

    @Test
    void divineItemsHaveTheirOwnValues() {
        Reforge fast = ReforgeLoader.getReforge("Fast");

        assertEquals(10, fast.getAfterCalculation(ItemStatistics.empty(),
                Rarity.COMMON.ordinal() + 1).getBase(ItemStatistic.BONUS_ATTACK_SPEED));
        assertEquals(70, fast.getAfterCalculation(ItemStatistics.empty(),
                Rarity.DIVINE.ordinal() + 1).getBase(ItemStatistic.BONUS_ATTACK_SPEED));
    }

    @Test
    void witheredAndAncientGrowWithTheCatacombsLevel() {
        hold(reforged(ItemType.ASPECT_OF_THE_DRAGON, "Withered"));
        wear("Ancient");
        double strength = statistic(ItemStatistic.STRENGTH);
        double critDamage = statistic(ItemStatistic.CRITICAL_DAMAGE);

        player.catacombsLevel = 30;

        assertEquals(strength + 30, statistic(ItemStatistic.STRENGTH), 0.001);
        assertEquals(critDamage + 4 * 30, statistic(ItemStatistic.CRITICAL_DAMAGE), 0.001);
    }

    @Test
    void perfectAndRenownedRaiseTheTotalPerPiece() {
        wear("Perfect");
        assertEquals(1.08, player.getStatistics().allStatistics().getAdditive(ItemStatistic.DEFENSE), 0.0001);

        wear("Renowned");
        assertEquals(1.04, player.getStatistics().allStatistics().getAdditive(ItemStatistic.STRENGTH), 0.0001);
        assertEquals(1, player.getStatistics().allStatistics().getAdditive(ItemStatistic.MAGIC_FIND), 0.0001);
    }

    @Test
    void saltyDoublesOnlyAtJerrysWorkshop() {
        SkyBlockItem rod = reforged(ItemType.ROD_OF_THE_SEA, "Salty");
        hold(rod);
        double hub = statistic(ItemStatistic.SEA_CREATURE_CHANCE);
        double bonus = rod.getAttributeHandler().getReforge().getAfterCalculation(
                ItemStatistics.empty(),
                rod.getAttributeHandler().getRarity().ordinal() + 1).getBase(ItemStatistic.SEA_CREATURE_CHANCE);

        server = ServerType.SKYBLOCK_JERRYS_WORKSHOP;

        assertTrue(bonus > 0);
        assertEquals(hub + bonus, statistic(ItemStatistic.SEA_CREATURE_CHANCE), 0.001);
    }

    @Test
    void cubicAndUndeadOnlyHelpAgainstTheirMobType() {
        SlayerMinionMob infernal = mob(MobType.INFERNAL);
        SlayerMinionMob undead = mob(MobType.UNDEAD);

        wear("Cubic");
        assertEquals(0.92, ReforgeBonuses.incomingMultiplier(player, infernal), 0.0001);
        assertEquals(1, ReforgeBonuses.incomingMultiplier(player, undead), 0.0001);
        wear("Undead");
        assertEquals(0.92, ReforgeBonuses.incomingMultiplier(player, undead), 0.0001);
    }

    @Test
    void fabledOnlyBoostsCriticalHits() {
        SkyBlockItem sword = reforged(ItemType.ASPECT_OF_THE_DRAGON, "Fabled");
        SlayerMinionMob mob = mob(MobType.UNDEAD);

        assertEquals(1, ReforgeBonuses.meleeMultiplier(player, sword, mob, false));
        for (int hit = 0; hit < 200; hit++) {
            double multiplier = ReforgeBonuses.meleeMultiplier(player, sword, mob, true);
            assertTrue(multiplier >= 1 && multiplier <= 1.15);
        }
    }

    @Test
    void fangedDoublesEverySeventhHit() {
        SkyBlockItem sword = reforged(ItemType.ASPECT_OF_THE_DRAGON, "Fanged");
        SlayerMinionMob mob = mob(MobType.UNDEAD);
        for (int hit = 1; hit <= 14; hit++) {
            assertEquals(hit % 7 == 0 ? 2 : 1, ReforgeBonuses.meleeMultiplier(player, sword, mob, true), "hit " + hit);
            mob.recordHit(player.getUuid());
        }
    }

    @Test
    void preciseNeedsTheHead() {
        hold(reforged(ItemType.RUNAANS_BOW, "Precise"));
        SlayerMinionMob mob = mob(MobType.UNDEAD);
        Pos feet = mob.getPosition();

        assertEquals(1.1, ReforgeBonuses.arrowMultiplier(player, mob, feet.add(0, mob.getEyeHeight(), 0)), 0.0001);
        assertEquals(1, ReforgeBonuses.arrowMultiplier(player, mob, feet.add(0, 0.8, 0)), 0.0001);
    }

    @Test
    void stonesOnlyFitTheirItems() {
        Reforge ridiculous = ReforgeLoader.getReforge("Ridiculous");
        assertTrue(ReforgeService.isApplicable(ridiculous, new SkyBlockItem(ItemType.SUPERIOR_DRAGON_HELMET)));
        assertFalse(ReforgeService.isApplicable(ridiculous, new SkyBlockItem(ItemType.SUPERIOR_DRAGON_CHESTPLATE)));

        Reforge warped = ReforgeLoader.getReforge("Warped");
        assertTrue(ReforgeService.isApplicable(warped, new SkyBlockItem(ItemType.ASPECT_OF_THE_END)));
        assertFalse(ReforgeService.isApplicable(warped, new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON)));
    }

    @Test
    void applyingAStoneNeedsTheMiningLevelAndCoins() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        SkyBlockItem claw = new SkyBlockItem(ItemType.DRAGON_CLAW);
        player.setCoins(150_000);
        player.miningLevel = 21;
        assertFalse(ReforgeService.applyStone(player, sword, claw));

        player.miningLevel = 22;
        assertTrue(ReforgeService.applyStone(player, sword, claw));
        assertEquals("Fabled", sword.getAttributeHandler().getReforge().getId());
        assertEquals(50_000, player.getCoins(), 0.001);

        assertFalse(ReforgeService.applyStone(player, sword, claw));
        assertEquals(50_000, player.getCoins(), 0.001);
    }

    @Test
    void basicReforgesCostTheSameForEveryRarity() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        player.setCoins(700);

        assertTrue(ReforgeService.applyBasic(player, sword));
        assertTrue(sword.getAttributeHandler().getReforge().isBlacksmith());
        assertEquals(200, player.getCoins(), 0.001);
        assertFalse(ReforgeService.applyBasic(player, sword));
    }

    @Test
    void slayerQuestsIgnoreSlipperyWeapons() {
        hold(reforged(ItemType.ASPECT_OF_THE_DRAGON, "Slippery"));
        assertTrue(ReforgeBonuses.blocksSlayerProgress(player));
        hold(reforged(ItemType.ASPECT_OF_THE_DRAGON, "Fabled"));
        assertFalse(ReforgeBonuses.blocksSlayerProgress(player));
        assertEquals(0, ReforgeBonuses.bonusLevels(player, EnchantmentType.LIFE_STEAL));
    }

    @Test
    void ridiculousTradesCritChanceForDefense() {
        PlayerItemOrigin.getFromCache(player.getUuid()).cache()
                .put(PlayerItemOrigin.HELMET, reforged(ItemType.SUPERIOR_DRAGON_HELMET, "Ridiculous"));
        double defense = statistic(ItemStatistic.DEFENSE);
        double critChance = statistic(ItemStatistic.CRITICAL_CHANCE);

        ReforgeBonuses.onSneak(player);
        ReforgeBonuses.onSneak(player);

        assertEquals(defense + 30, statistic(ItemStatistic.DEFENSE), 0.001);
        assertEquals(critChance - 20, statistic(ItemStatistic.CRITICAL_CHANCE), 0.001);
    }

    @Test
    void coldfusedDaggersBreakPillarsFasterAndGetStronger() {
        hold(reforged(ItemType.BURSTFIRE_DAGGER, "Coldfused"));
        double trueDefense = statistic(ItemStatistic.TRUE_DEFENSE);
        double damage = player.getStatistics().allStatistics().getAdditive(ItemStatistic.DAMAGE);

        assertEquals(2, ReforgeBonuses.firePillarHits(player));
        ReforgeBonuses.onFirePillarBroken(player);
        ReforgeBonuses.onFirePillarBroken(player);

        assertEquals(trueDefense + 30, statistic(ItemStatistic.TRUE_DEFENSE), 0.001);
        assertEquals(damage + 0.15, player.getStatistics().allStatistics().getAdditive(ItemStatistic.DAMAGE), 0.0001);
    }

    @Test
    void bloodSoakedCloaksRaiseHealingEnchantments() {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue()
                .setCloak(reforged(ItemType.GHAST_CLOAK, "Blood-Soaked").toUnderstandable());

        assertEquals(1, ReforgeBonuses.bonusLevels(player, EnchantmentType.VAMPIRISM));
        assertEquals(0, ReforgeBonuses.bonusLevels(player, EnchantmentType.SHARPNESS));
    }

    @Test
    void chompRemembersEveryKindOfLavaSeaCreature() {
        SkyBlockItem rod = reforged(ItemType.ROD_OF_THE_SEA, "Chomp");
        player.getInventory().setItemStack(5, rod.getItemStack());
        hold(reforged(ItemType.ASPECT_OF_THE_DRAGON, "Fabled"));
        ReforgeBonuses.onMobKilled(player, SeaCreatureMob.create(LavaSeaCreatureProfiles.TAURUS));
        ReforgeBonuses.onMobKilled(player, SeaCreatureMob.create(LavaSeaCreatureProfiles.TAURUS));
        ReforgeBonuses.onMobKilled(player, SeaCreatureMob.create(LavaSeaCreatureProfiles.THUNDER));
        ReforgeBonuses.onMobKilled(player, SeaCreatureMob.create(WaterSeaCreatures.ALL.getFirst()));

        SkyBlockItem used = new SkyBlockItem(player.getInventory().getItemStack(5));
        assertEquals(Set.of("TAURUS", "THUNDER"), used.getAttributeHandler().getLavaSeaCreaturesKilled());
        assertEquals(2, ReforgeBonuses.lavaSeaCreatureReduction(used));
        assertEquals(0, ReforgeBonuses.lavaSeaCreatureReduction(rod));

        SeaCreatureMob taurus = SeaCreatureMob.create(LavaSeaCreatureProfiles.TAURUS);
        float health = taurus.getHealth();
        taurus.reduceHealth(20);
        assertEquals(health * 0.8, taurus.getHealth(), health * 0.001);
    }

    @Test
    void mantidCountsTheLastTwentyPests() {
        wear("Mantid");
        double before = statistic(ItemStatistic.BONUS_PEST_CHANCE);
        ReforgeBonuses.onPestKilled(player);
        assertEquals(before + 4 * 0.25, statistic(ItemStatistic.BONUS_PEST_CHANCE), 0.001);

        for (int pest = 0; pest < 40; pest++) ReforgeBonuses.onPestKilled(player);
        assertEquals(before + 4 * 5, statistic(ItemStatistic.BONUS_PEST_CHANCE), 0.001);
    }

    @Test
    void thornyGrowsWithTheThornsOfTheArmor() {
        wear("Perfect");
        for (PlayerItemOrigin origin : List.of(PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE)) {
            PlayerItemOrigin.getFromCache(player.getUuid()).get(origin).getAttributeHandler()
                    .addEnchantment(new SkyBlockEnchantment(EnchantmentType.THORNS, 3));
        }
        SkyBlockItem cloak = reforged(ItemType.GHAST_CLOAK, "Thorny");

        assertEquals(0.6, ReforgeBonuses.getStatistics(player, cloak, cloak.getAttributeHandler().getReforge())
                .getBase(ItemStatistic.OVERBLOOM), 0.0001);
    }

    @Test
    void candiedAndMarshyCountEveryPiece() {
        wear("Candied");
        assertEquals(1.04, ReforgeBonuses.candyMultiplier(player), 0.0001);
        assertEquals(1, ReforgeBonuses.forestWhispersMultiplier(player), 0.0001);
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue()
                .setCloak(reforged(ItemType.GHAST_CLOAK, "Marshy").toUnderstandable());
        assertEquals(1.01, ReforgeBonuses.forestWhispersMultiplier(player), 0.0001);
    }

    @Test
    void vacuumsTakeTheirStones() {
        SkyBlockItem vacuum = new SkyBlockItem(ItemType.INFINI_VACUUM);
        player.setCoins(200_000);
        player.miningLevel = 15;
        assertTrue(ReforgeService.applyStone(player, vacuum, new SkyBlockItem(ItemType.CLIPPED_WINGS)));
        assertEquals(2, ReforgeBonuses.pestDamageMultiplier(vacuum));
        assertEquals(0, ReforgeBonuses.pestFortune(vacuum));
        assertTrue(ReforgeService.applyStone(player, vacuum, new SkyBlockItem(ItemType.BEADY_EYES)));
        assertEquals(100, ReforgeBonuses.pestFortune(vacuum));
    }

    @Test
    void onlyStonesWithoutTheirSystemAreUnfinished() {
        Set<String> unfinished = Arrays.stream(ItemType.values()).map(SkyBlockItem::new)
                .filter(item -> item.hasComponent(ReforgeStoneComponent.class) && item.hasComponent(NotFinishedYetComponent.class))
                .map(item -> item.getItemType().name()).collect(Collectors.toSet());
        assertEquals(Set.of("BLAZEN_SPHERE", "HOT_STUFF", "FRIGID_HUSK", "PETRIFIED_STARFALL", "DAEDALUS_NOTES",
                "GEOMETRIC_ODDITY", "MORNING_DEW", "EXTREMELY_MILD_ADHESIVE", "HASHBROWN", "SPIRIT_DECOY"), unfinished);
    }

    @Test
    void gildedPaysTheAmountsOfTheTable() {
        assertEquals(100, ReforgeBonuses.gildedCoins(0, 0));
        assertEquals(1_000, ReforgeBonuses.gildedCoins(75, 0));
        assertEquals(1_000_000, ReforgeBonuses.gildedCoins(99.985, 0));
    }

    private static SkyBlockItem reforged(ItemType type, String reforge) {
        SkyBlockItem item = new SkyBlockItem(type);
        item.getAttributeHandler().setReforge(reforge);
        assertNotNull(item.getAttributeHandler().getReforge(), type + " cannot have " + reforge);
        return item;
    }

    private void hold(SkyBlockItem item) {
        player.setItemInMainHand(item.getItemStack());
    }

    private void wear(String reforge) {
        PlayerItemOrigin.setCache(player.getUuid(), new PlayerItemOrigin.OriginCache(new HashMap<>(Map.of(
                PlayerItemOrigin.HELMET, reforged(ItemType.SUPERIOR_DRAGON_HELMET, reforge),
                PlayerItemOrigin.CHESTPLATE, reforged(ItemType.SUPERIOR_DRAGON_CHESTPLATE, reforge),
                PlayerItemOrigin.LEGGINGS, reforged(ItemType.SUPERIOR_DRAGON_LEGGINGS, reforge),
                PlayerItemOrigin.BOOTS, reforged(ItemType.SUPERIOR_DRAGON_BOOTS, reforge)))));
    }

    private double statistic(ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    private static SlayerMinionMob mob(MobType type) {
        return SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Minion", 100, EntityType.ZOMBIE, 1_000_000, 100, 100, List.of(type)));
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        /** Only the gear and active buffs; the other sources need configuration that is not loaded here. */
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allNonPetStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                ItemStatistics total = ItemStatistics.add(ItemStatistic.getOfAllBaseValues(),
                        ItemStatistics.add(allArmorStatistics(causer, enemy), mainHandStatistics(causer, enemy)));
                for (TemporaryStatistic buff : getDisplayableActiveEffects()) {
                    total = ItemStatistics.add(total, buff.getStatistics());
                }
                return total;
            }
        };
        private int catacombsLevel;
        private int miningLevel;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "ReforgeTest"), new PlayerConnection() {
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
        public DatapointDungeons.DungeonData getDungeonData() {
            return new DatapointDungeons.DungeonData() {
                @Override
                public int catacombsLevel() {
                    return catacombsLevel;
                }
            };
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            HashMap<SkillCategories, Double> experience = new HashMap<>();
            for (SkillCategories category : SkillCategories.values()) experience.put(category, 0D);
            return new DatapointSkills.PlayerSkills(experience, ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return switch (category) {
                        case MINING -> miningLevel;
                        case COMBAT -> COMBAT_LEVEL;
                        default -> super.getCurrentLevel(category);
                    };
                }
            };
        }
    }
}
