package net.swofty.type.skyblockgeneric.item.upgrade;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.EntityType;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.gui.inventories.blacksmith.GUIEssenceShop;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.GUIEssencePerkShop;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EssencePerkTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");

    private HypixelTypeLoader originalTypeLoader;
    private SkyBlockPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws IOException {
        LevelTestServer.load();
        Set<String> sold = new HashSet<>(Set.of("DRAGON_SCALE", "DRAGON_CLAW", "DRAGON_HORN", "PEARLESCENT_DYE",
                "ENDERMAN_CORTEX_REWRITER", "ENCHANTED_BOOK", "WOODEN_BAIT", "INFINIPOT"));
        for (String file : List.of("miscellaneous/end.yml", "dyes.yml", "enchantment.yml", "fishing/baits.yml",
                "accessories/dungeon.yml")) {
            for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(ITEMS.resolve(file).toFile()).get("items")) {
                if (sold.remove(String.valueOf(item.get("id")))) ItemConfigParser.parseItem(item);
            }
        }
        assertEquals(Set.of(), sold);
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        visit(ServerType.SKYBLOCK_HUB);
        player = LevelTestServer.player();
    }

    @AfterEach
    void cleanup() {
        ViewNavigator.remove(player);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void everyPerkIsSoldInTheShopOfItsEssence() {
        for (EssencePerk perk : EssencePerk.values()) {
            assertEquals(perk.getValues().length, perk.getCosts().length, perk.name());
            assertEquals(List.of(perk.getEssence()), Arrays.stream(EssenceShop.values())
                    .filter(shop -> shop.getPerks().containsValue(perk)).map(EssenceShop::getEssence).toList(), perk.name());
        }
    }

    @Test
    void perksFromBeforeTheOtherShopsAreKept() {
        DatapointMapStringLong datapoint = perks();
        assertEquals("crimson_essence_perks", datapoint.getKey());
        datapoint.setValue(datapoint.getSerializer().deserialize("{\"CRIMSON_TRAINING\":2,\"HEADSTART\":5}"));
        assertEquals(5, EssencePerk.CRIMSON_TRAINING.getValue(player));
        assertEquals(50, EssencePerk.HEADSTART.getValue(player));

        Essence.WITHER.add(player, 100);
        assertTrue(EssencePerk.FORBIDDEN_HEALTH.upgrade(player));
        assertEquals(2, EssencePerk.CRIMSON_TRAINING.getLevel(player));
        assertEquals(1, EssencePerk.FORBIDDEN_HEALTH.getLevel(player));
    }

    @Test
    void perksWithoutTheirSystemCannotBeBought() {
        List<EssencePerk> unfinished = Arrays.stream(EssencePerk.values()).filter(perk -> !perk.isFinished()).toList();
        assertEquals(12, unfinished.size());
        for (EssencePerk perk : unfinished) {
            long before = 1_000_000;
            perk.getEssence().add(player, before - perk.getEssence().get(player));
            assertFalse(perk.upgrade(player), perk.name());
            assertEquals(before, perk.getEssence().get(player));
        }
    }

    @Test
    void statisticsCountOnTheirIslands() {
        max(EssencePerk.HEALTH_ESSENCE, EssencePerk.FORBIDDEN_HEALTH, EssencePerk.ENDER_TRAINING, EssencePerk.SPIDER_TRAINING,
                EssencePerk.EAGER_MINER, EssencePerk.UNDER_PRESSURE, EssencePerk.UNBREAKING, EssencePerk.FOREST_TRAINING);
        assertEquals(10, statistic(ItemStatistic.HEALTH));
        assertEquals(10, statistic(ItemStatistic.VITALITY));
        assertEquals(0, statistic(ItemStatistic.COMBAT_WISDOM));

        visit(ServerType.SKYBLOCK_DUNGEON);
        assertEquals(135, statistic(ItemStatistic.HEALTH));
        visit(ServerType.SKYBLOCK_THE_END);
        assertEquals(7, statistic(ItemStatistic.COMBAT_WISDOM));
        visit(ServerType.SKYBLOCK_SPIDERS_DEN);
        assertEquals(10, statistic(ItemStatistic.COMBAT_WISDOM));
        visit(ServerType.SKYBLOCK_DEEP_CAVERNS);
        assertEquals(100, statistic(ItemStatistic.MINING_SPEED));
        assertEquals(25, statistic(ItemStatistic.STRENGTH));
        visit(ServerType.SKYBLOCK_GALATEA);
        assertEquals(6, statistic(ItemStatistic.FORAGING_WISDOM));
        assertEquals(0, statistic(ItemStatistic.MINING_SPEED));
    }

    @Test
    void spidersAndEndermenAreFoughtDifferently() {
        max(EssencePerk.BANE, EssencePerk.VERMIN_CONTROL, EssencePerk.ONE_PUNCH);
        SlayerMinionMob spider = mob(EntityType.CAVE_SPIDER);
        SlayerMinionMob enderman = mob(EntityType.ENDERMAN);

        assertEquals(15, EssencePerk.additiveDamage(player, spider));
        assertEquals(0.85, EssencePerk.incomingDamageMultiplier(player, spider), 0.0001);
        assertEquals(0, EssencePerk.openingDamage(player, spider));
        assertEquals(0, EssencePerk.additiveDamage(player, enderman));
        assertEquals(1, EssencePerk.incomingDamageMultiplier(player, enderman));
        assertEquals(2_500, EssencePerk.openingDamage(player, enderman));
        enderman.recordHit(player.getUuid());
        assertEquals(0, EssencePerk.openingDamage(player, enderman));
    }

    @Test
    void classExperienceAndTrophyFishHaveTheirOwnPerk() {
        max(EssencePerk.TOXOPHILITE, EssencePerk.MIDAS_LURE);
        assertEquals(1.1, EssencePerk.classExperienceMultiplier(player, DungeonClassType.ARCHER), 0.0001);
        assertEquals(1, EssencePerk.classExperienceMultiplier(player, DungeonClassType.MAGE));
        assertEquals(1.2, EssencePerk.trophyTierMultiplier(player, TrophyTier.GOLD), 0.0001);
        assertEquals(1, EssencePerk.trophyTierMultiplier(player, TrophyTier.DIAMOND));
    }

    @Test
    void everyPerkLevelIsWorthSkyBlockExperienceOnce() {
        Essence.DRAGON.add(player, 600);
        for (int level = 0; level < 3; level++) assertTrue(EssencePerk.ONE_PUNCH.upgrade(player));
        assertFalse(EssencePerk.ONE_PUNCH.upgrade(player));
        assertEquals(0, Essence.DRAGON.get(player));

        for (int refresh = 0; refresh < 2; refresh++) player.getSkyBlockExperience().refresh(SkyBlockLevelTask.DRAGON_ESSENCE_SHOP);
        assertEquals(2 + 2 + 3, player.getSkyBlockExperience().getTotalXP());
    }

    @ParameterizedTest
    @EnumSource(EssenceShop.class)
    void theMenuShowsPricesAndWhatIsUnfinished(EssenceShop shop) {
        Inventory menu = open(new GUIEssencePerkShop(shop));
        shop.getPerks().forEach((slot, perk) -> {
            ItemStack item = menu.getItemStack(slot);
            assertEquals(perk.getDisplayName() + " I", plain(item.get(DataComponents.CUSTOM_NAME)));
            assertEquals(!perk.isFinished(), lore(item).contains("PERK IS NOT FINISHED!"), perk.name());
        });
        shop.getOffers().forEach((slot, offer) -> assertTrue(lore(menu.getItemStack(slot)).contains("Click to trade!")));
    }

    @Test
    void malikLeadsToBothOfHisShops() {
        Inventory menu = open(new GUIEssenceShop());
        assertEquals("Undead Essence Shop", plain(menu.getItemStack(21).get(DataComponents.CUSTOM_NAME)));
        assertEquals("Wither Essence Shop", plain(menu.getItemStack(23).get(DataComponents.CUSTOM_NAME)));
    }

    private void max(EssencePerk... bought) {
        for (EssencePerk perk : bought) {
            perk.getEssence().add(player, Arrays.stream(perk.getCosts()).sum());
            for (int level = 0; level < perk.getMaximumLevel(); level++) assertTrue(perk.upgrade(player), perk.name());
        }
    }

    private double statistic(ItemStatistic statistic) {
        return EssencePerk.statistics(player).getBase(statistic);
    }

    private DatapointMapStringLong perks() {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ESSENCE_PERKS, DatapointMapStringLong.class);
    }

    private Inventory open(StatelessView view) {
        player.openView(view);
        return (Inventory) player.getOpenInventory();
    }

    private static List<String> lore(ItemStack item) {
        return item.get(DataComponents.LORE).stream().map(EssencePerkTest::plain).toList();
    }

    private static String plain(Component text) {
        return PlainTextComponentSerializer.plainText().serialize(text);
    }

    private static SlayerMinionMob mob(EntityType type) {
        return SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Mob", 100, type, 1_000, 100, 100, List.of(MobType.ARTHROPOD)));
    }

    private void visit(ServerType type) {
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? type : null));
    }
}
