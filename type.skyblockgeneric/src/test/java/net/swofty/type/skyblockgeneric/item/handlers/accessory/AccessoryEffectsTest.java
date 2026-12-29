package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.lang.reflect.Proxy;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.HypixelConst;
import net.swofty.commons.ServerType;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.damage.Damage;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import java.io.File;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.hub.MobCryptGhoul;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.hub.MobRuinsWolf;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.item.events.AccessoryIncomingDamageEvent;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessoryEffectsTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        AccessoryRegistry.load(new File("../configuration/skyblock/accessories.yml"));
        for (String file : List.of("accessories", "combat/slayer_drops.yml", "compactedItems.yml", "miscellaneous/end.yml",
                "sacks/miningSacks.yml")) {
            for (var yaml : file.endsWith(".yml") ? List.of(ITEMS.resolve(file).toFile())
                    : YamlFileUtils.getYamlFiles(ITEMS.resolve(file).toFile())) {
                for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(yaml).get("items")) {
                    assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
                }
            }
        }
    }

    /** Item lore looks up collections, whose loader only finds its files from the server's working directory. */
    @BeforeAll
    static void useEmptyCollections() throws Exception {
        setCollections(new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.STONE;
            }

            @Override
            public Text getName() {
                return Text.empty();
            }

            @Override
            public ItemCollection[] getCollections() {
                return new ItemCollection[0];
            }
        });
    }

    @AfterAll
    static void restoreCollections() throws Exception {
        setCollections(null);
    }

    private static void setCollections(CollectionCategory category) throws Exception {
        Field field = CollectionCategories.class.getDeclaredField("category");
        field.setAccessible(true);
        for (CollectionCategories categories : CollectionCategories.values()) field.set(categories, category);
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
    }

    @Test
    void onlyTheHighestTierOfALineGivesItsStatistics() {
        assertEquals(100, statistic(ItemStatistic.SPEED));
        carry(ItemType.SPEED_TALISMAN, ItemType.SPEED_ARTIFACT, ItemType.SPEED_RING, ItemType.TITANIUM_TALISMAN);

        assertEquals(105, statistic(ItemStatistic.SPEED), 1e-6);
        assertEquals(Set.of(ItemType.SPEED_ARTIFACT), player.getStatistics().getActiveAccessories().stream()
                .filter(type -> type.name().startsWith("SPEED")).collect(Collectors.toSet()));
    }

    @Test
    void accessoriesInTheBagCountToo() {
        player.getAccessoryBag().setInSlot(0, new SkyBlockItem(ItemType.RAZOR_SHARP_SHARK_TOOTH_NECKLACE));
        player.getStatistics().updateAccessoryStatistics();
        assertEquals(10, statistic(ItemStatistic.STRENGTH), 1e-6);
    }

    @Test
    void talismansWeakenOnlyTheirMobType() {
        carry(ItemType.ZOMBIE_TALISMAN);
        assertEquals(95, damageFrom(new MobCryptGhoul()), 1e-3);
        assertEquals(100, damageFrom(new MobRuinsWolf()), 1e-3);

        carry(ItemType.WOLF_TALISMAN);
        assertEquals(95, damageFrom(new MobRuinsWolf()), 1e-3);
        assertEquals(95, damageFrom(new MobCryptGhoul()), 1e-3);
    }

    @Test
    void tarantulaStrengthensEveryTenthHit() {
        carry(ItemType.TARANTULA_TALISMAN);
        SkyBlockMob mob = new MobCryptGhoul();
        for (int hit = 1; hit <= 20; hit++) {
            assertEquals(hit % 10 == 0 ? 1.1 : 1, AccessoryEffects.meleeDamageMultiplier(player, mob), 1e-9, "hit " + hit);
            mob.recordHit(player.getUuid());
        }
    }

    @Test
    void switchedOffAccessoriesGiveNothing() {
        SkyBlockItem badge = new SkyBlockItem(ItemType.PESTHUNTER_BADGE);
        assertTrue(AccessoryToggle.isEnabled(badge));
        assertFalse(AccessoryToggle.isEnabled(new SkyBlockItem(ItemType.POCKET_ESPRESSO_MACHINE)));

        badge.getAttribute("accessory_toggle").setValue("OFF");
        player.getInventory().setItemStack(0, badge.getItemStack());
        player.getStatistics().updateAccessoryStatistics();
        assertEquals(0, statistic(ItemStatistic.BONUS_PEST_CHANCE));
    }

    @Test
    void nightVisionLastsAsLongAsTheCharmIsCarried() {
        carry(ItemType.NIGHT_VISION_CHARM);
        AccessoryEffects.updateNightVision(player);
        assertTrue(player.hasEffect(PotionEffect.NIGHT_VISION));

        player.getInventory().clear();
        player.getStatistics().updateAccessoryStatistics();
        AccessoryEffects.updateNightVision(player);
        assertFalse(player.hasEffect(PotionEffect.NIGHT_VISION));
    }

    @Test
    void piggyBankCracksThenBreaks() {
        carry(ItemType.PIGGY_BANK);
        player.setCoins(1_000_000);
        assertEquals(10_000, PiggyBank.absorbDeath(player, 10_000));
        assertEquals(ItemType.PIGGY_BANK, typeInSlot(0));

        assertEquals(0, PiggyBank.absorbDeath(player, 500_000));
        assertEquals(ItemType.CRACKED_PIGGY_BANK, typeInSlot(0));
        assertEquals(50_000, PiggyBank.absorbDeath(player, 500_000), 1e-6);
        assertEquals(ItemType.BROKEN_PIGGY_BANK, typeInSlot(0));
        assertEquals(500_000, PiggyBank.absorbDeath(player, 500_000));
    }

    @Test
    void deletorDiscardsOnlyTheConfiguredLoot() {
        SkyBlockItem deletor = new SkyBlockItem(ItemType.PERSONAL_DELETOR_4000);
        PersonalAutomation.setFilter(deletor, List.of(ItemType.ROTTEN_FLESH, ItemType.BONE));
        ItemStack stored = deletor.getItemStack();
        assertEquals(List.of(ItemType.ROTTEN_FLESH, ItemType.BONE), PersonalAutomation.filter(new SkyBlockItem(stored)));
        player.getInventory().setItemStack(0, stored);
        player.getStatistics().updateAccessoryStatistics();

        PersonalAutomation.receive(player, new SkyBlockItem(ItemType.ROTTEN_FLESH, 5));
        PersonalAutomation.receive(player, new SkyBlockItem(ItemType.STRING, 5));
        assertEquals(0, player.getAmountInInventory(ItemType.ROTTEN_FLESH));
        assertEquals(5, player.getAmountInInventory(ItemType.STRING));
    }

    @Test
    void compactorCraftsTheEnchantedItem() {
        SkyBlockRecipe<?> recipe = new SkyBlockItem(ItemType.ENCHANTED_COBBLESTONE)
                .getComponent(CraftableComponent.class).getRecipes().getFirst();
        recipe.setCanCraft(_ -> new SkyBlockRecipe.CraftingResult(true, null));
        recipe.init();
        assertFalse(PersonalAutomation.canFilter(ItemType.PERSONAL_COMPACTOR_4000, new SkyBlockItem(ItemType.COBBLESTONE)));
        assertTrue(PersonalAutomation.canFilter(ItemType.PERSONAL_COMPACTOR_4000, new SkyBlockItem(ItemType.ENCHANTED_COBBLESTONE)));

        SkyBlockItem compactor = new SkyBlockItem(ItemType.PERSONAL_COMPACTOR_4000);
        PersonalAutomation.setFilter(compactor, List.of(ItemType.ENCHANTED_COBBLESTONE));
        player.getInventory().setItemStack(0, compactor.getItemStack());
        player.getStatistics().updateAccessoryStatistics();

        for (int stack = 0; stack < 3; stack++) {
            PersonalAutomation.receive(player, new SkyBlockItem(ItemType.COBBLESTONE, 60));
        }
        assertEquals(20, player.getAmountInInventory(ItemType.COBBLESTONE));
        assertEquals(1, player.getAmountInInventory(ItemType.ENCHANTED_COBBLESTONE));
    }

    @Test
    void sackCompactorsLeaveAQuarterOfTheSackAsItIs() {
        SkyBlockRecipe<?> recipe = new SkyBlockItem(ItemType.ENCHANTED_COBBLESTONE)
                .getComponent(CraftableComponent.class).getRecipes().getFirst();
        recipe.setCanCraft(_ -> new SkyBlockRecipe.CraftingResult(true, null));
        recipe.init();
        SkyBlockItem compactor = new SkyBlockItem(ItemType.PERSONAL_COMPACTOR_MINING_4000);
        PersonalAutomation.setFilter(compactor, List.of(ItemType.ENCHANTED_COBBLESTONE));
        player.getInventory().setItemStack(0, compactor.getItemStack());
        player.getInventory().setItemStack(1, new SkyBlockItem(ItemType.SMALL_MINING_SACK).getItemStack());
        player.getStatistics().updateAccessoryStatistics();
        int kept = player.getSackCapacity(ItemType.COBBLESTONE) / 4;
        assertTrue(kept > 0);

        player.giveLoot(new SkyBlockItem(ItemType.COBBLESTONE), kept + 159, null);
        assertEquals(kept + 159, player.getSackItems().getAmount(ItemType.COBBLESTONE));
        player.giveLoot(new SkyBlockItem(ItemType.COBBLESTONE), 1, null);
        assertEquals(kept, player.getSackItems().getAmount(ItemType.COBBLESTONE));
        assertEquals(1, player.getAmountInInventory(ItemType.ENCHANTED_COBBLESTONE));
    }

    @Test
    void soulflowTurnsIntoOverflowManaOnlyUpToTheLimit() {
        DatapointInteger soulflow = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class);
        soulflow.setValue(100);
        player.setAccessories(new SkyBlockItem(ItemType.SOULFLOW_PILE));

        SoulflowAccessories.convert(player);
        assertEquals(200, player.getOverflowMana(), 1e-3);
        assertEquals(95, soulflow.getValue());
        SoulflowAccessories.convert(player);
        assertEquals(95, soulflow.getValue());

        player.setMana(player.getMana() - 150);
        player.trimMana();
        assertEquals(50, player.getOverflowMana(), 1e-3);
    }

    @Test
    void crystalsAndCampfireBadgesFollowTheirCondition() {
        Set<ItemType> night = Set.of(ItemType.NIGHT_CRYSTAL);
        assertEquals(5, AccessoryEffects.timeOfDay(night, 22).getOverall(ItemStatistic.STRENGTH));
        assertEquals(0, AccessoryEffects.timeOfDay(night, 12).getOverall(ItemStatistic.STRENGTH));
        assertEquals(30, AccessoryEffects.burningDefense(Set.of(ItemType.SOUL_CAMPFIRE_TALISMAN_29)));
        assertEquals(0, AccessoryEffects.burningDefense(night));
    }

    @Test
    @SuppressWarnings("unchecked")
    void finishedAccessoriesUnlockedByACollectionHaveARecipe() throws Exception {
        for (var yaml : YamlFileUtils.getYamlFiles(Path.of("..", "configuration", "skyblock", "collections").toFile())) {
            for (Object id : unlockedItems(YamlFileUtils.loadYaml(yaml))) {
                ConfigurableSkyBlockItem item = ConfigurableSkyBlockItem.getFromID(String.valueOf(id));
                if (item == null || !item.hasComponent(AccessoryComponent.class)
                        || item.hasComponent(NotFinishedYetComponent.class)) continue;
                assertTrue(item.hasComponent(CraftableComponent.class), String.valueOf(id));
            }
        }
    }

    @Test
    void masterSkullsOnlyWorkInMasterMode() {
        carry(ItemType.MASTER_SKULL_TIER_1, ItemType.MASTER_SKULL_TIER_5);
        assertEquals(1, multiplier(ItemStatistic.HEALTH), 1e-9);
        player.run = new DungeonRun(UUID.randomUUID(), CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, 0);
        assertEquals(1, multiplier(ItemStatistic.HEALTH), 1e-9);

        player.run = new DungeonRun(UUID.randomUUID(), CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, 0);
        assertEquals(1.06, multiplier(ItemStatistic.HEALTH), 1e-9);
        carry(ItemType.MASTER_SKULL_TIER_7);
        assertEquals(1.1, multiplier(ItemStatistic.HEALTH), 1e-9);
        assertEquals(1.1, multiplier(ItemStatistic.STRENGTH), 1e-9);
    }

    private double multiplier(ItemStatistic statistic) {
        return AccessoryEffects.statistics(player, null).getMultiplicative(statistic);
    }

    @Test
    void lightningRodsAndCenturyTalismansStrengthenWeatherAndCakes() {
        assertEquals(1, AccessoryEffects.weatherMultiplier(player));
        carry(ItemType.POCKET_LIGHTNING_ROD, ItemType.OXIDIZED_POCKET_LIGHTNING_ROD, ItemType.CENTURY_RING);
        assertEquals(1.2, AccessoryEffects.weatherMultiplier(player), 1e-9);
        assertEquals(1.02, AccessoryEffects.cakeSoulMultiplier(player), 1e-9);
    }

    @Test
    void theBucketOfDyeOnlyHelpsWithDyesThatColorArmor() {
        assertEquals(1, AccessoryEffects.dropChanceMultiplier(player, ItemType.FLAME_DYE));
        carry(ItemType.BUCKET_OF_DYE);
        assertEquals(1.01, AccessoryEffects.dropChanceMultiplier(player, ItemType.FLAME_DYE));
        assertEquals(1, AccessoryEffects.dropChanceMultiplier(player, ItemType.PINK_DYE));
        assertEquals(1, AccessoryEffects.dropChanceMultiplier(player, ItemType.BLAZE_ROD));
    }

    @Test
    void anitaFavorsOneCropForTheDayOfAContest() {
        ItemStatistic crop = SeasonalAccessories.contestCrop(0);
        assertNotNull(crop);
        assertEquals(crop, SeasonalAccessories.contestCrop(SkyBlockCalendar.DAY - 1));
        assertNull(SeasonalAccessories.contestCrop(SkyBlockCalendar.DAY));
        assertNull(SeasonalAccessories.contestCrop(3L * SkyBlockCalendar.DAY - 1));
        assertNotNull(SeasonalAccessories.contestCrop(3L * SkyBlockCalendar.DAY));
    }

    @Test
    void theTalismansMakeImmuneToFireAndLavaOutsideOfTheCrimsonIsle() {
        carry(ItemType.FIRE_TALISMAN, ItemType.LAVA_TALISMAN);
        assertEquals(0, environmentalDamage(DamageType.ON_FIRE));
        assertEquals(0, environmentalDamage(DamageType.LAVA));
        assertEquals(100, environmentalDamage(DamageType.FALL));

        HypixelTypeLoader original = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_CRIMSON_ISLE : null));
        assertEquals(80, environmentalDamage(DamageType.LAVA), 1e-3);
        HypixelConst.setTypeLoader(original);
    }

    private float environmentalDamage(RegistryKey<DamageType> type) {
        return AccessoryEffects.reduceEnvironmentalDamage(player, new Damage(type, null, null, null, 100));
    }

    @Test
    void badgesAddVotesAndTheArtifactOfControlDoublesThem() {
        assertEquals(1, AccessoryEffects.votes(player, 1));
        carry(ItemType.VOTER_BADGE, ItemType.VOTER_BADGE_SUPREME);
        assertEquals(13, AccessoryEffects.votes(player, 1));
        carry(ItemType.ARTIFACT_OF_CONTROL);
        assertEquals(26, AccessoryEffects.votes(player, 1));
    }

    @Test
    void theBloodGodCrestGrowsWithTheDigitsOfItsCounter() {
        carry(ItemType.BLOOD_GOD_CREST);
        assertEquals(0, statistic(ItemStatistic.STRENGTH));
        for (int kill = 0; kill < 10; kill++) AccessoryGrowth.count(player, AccessoryGrowth.KILL_COUNTERS);
        player.getStatistics().updateAccessoryStatistics();
        assertEquals(2, statistic(ItemStatistic.STRENGTH), 1e-6);

        SkyBlockItem crest = new SkyBlockItem(player.getInventory().getItemStack(0));
        assertEquals(List.of("<7>Counter: <e>10"), AccessoryGrowth.lore(crest, player));
    }

    @Test
    void intelligencePointsMultiplyWhatIsThere() {
        carry(ItemType.IQ_POINT, ItemType.TWO_IQ_POINT);
        assertEquals(1.02, AccessoryEffects.statistics(player, null).getMultiplicative(ItemStatistic.INTELLIGENCE), 1e-9);
    }

    @Test
    void theMagicBallAnswersOncePerSeasonForEveryone() {
        for (SeasonalAccessories.Season season : SeasonalAccessories.Season.values()) {
            assertEquals(SeasonalAccessories.fortune(400, season), SeasonalAccessories.fortune(400, season));
        }
        carry(ItemType.MAGIC_8_BALL);
        ItemStatistics statistics = AccessoryEffects.statistics(player, null);
        long wisdoms = ItemStatistic.WISDOM_STATS.stream().filter(wisdom -> statistics.getBase(wisdom) == 1).count();
        assertEquals(1, wisdoms);
    }

    @Test
    void frogBooksOnlyFindMoreOnAnimals() {
        carry(ItemType.APPLICANT_STATEMENT, ItemType.PHD_GRIMOIRE);
        Set<ItemType> active = player.getStatistics().getActiveAccessories();
        assertEquals(4, AccessoryEffects.magicFindAgainst(active, new MobRuinsWolf()));
        assertEquals(0, AccessoryEffects.magicFindAgainst(active, new MobCryptGhoul()));
    }

    @Test
    void everyWeddingRingIsLuckierThanTheOneBefore() {
        carry(ItemType.WEDDING_RING_9);
        int doubled = 0;
        for (int hit = 0; hit < 20_000; hit++) {
            if (AccessoryEffects.outgoingDamageMultiplier(player, new MobCryptGhoul()) == 2) doubled++;
        }
        assertEquals(200, doubled, 80);
    }

    @Test
    void theInfinipotAndTheGobblerRememberTheirChoice() {
        for (ItemType type : List.of(ItemType.INFINIPOT, ItemType.CATACOMBS_GOBBLER)) {
            SkyBlockItem accessory = new SkyBlockItem(type);
            assertEquals("", DungeonAccessories.chosen(accessory).id());
            DungeonAccessories.Choice best = DungeonAccessories.choices(type).getLast();
            DungeonAccessories.choose(accessory, best);
            assertEquals(best, DungeonAccessories.chosen(new SkyBlockItem(accessory.getItemStack())));
        }
        assertEquals(8, DungeonAccessories.choices(ItemType.INFINIPOT).size());
    }

    private static List<Object> unlockedItems(Object node) {
        if (node instanceof List<?> list) return list.stream().flatMap(entry -> unlockedItems(entry).stream()).toList();
        if (!(node instanceof Map<?, ?> map)) return List.of();
        if (map.containsKey("unlockedItemType")) return List.of(map.get("unlockedItemType"));
        return map.values().stream().flatMap(entry -> unlockedItems(entry).stream()).toList();
    }

    private void carry(ItemType... accessories) {
        for (ItemType accessory : accessories) {
            int slot = 0;
            while (player.getInventory().getItemStack(slot).material() != Material.AIR) slot++;
            player.getInventory().setItemStack(slot, new SkyBlockItem(accessory).getItemStack());
        }
        player.getStatistics().updateAccessoryStatistics();
    }

    private double statistic(ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    private double damageFrom(SkyBlockMob mob) {
        PlayerDamagedByMobValueUpdateEvent event = new PlayerDamagedByMobValueUpdateEvent(player, 100F, mob);
        new AccessoryIncomingDamageEvent().run(event);
        return ((Number) event.getValue()).doubleValue();
    }

    private ItemType typeInSlot(int slot) {
        return new SkyBlockItem(player.getInventory().getItemStack(slot)).getAttributeHandler().getPotentialType();
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private final TestStatistics testStatistics = new TestStatistics(this);
        private DungeonRun run;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "AccessoryTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        private void setAccessories(SkyBlockItem... accessories) {
            testStatistics.accessories = List.of(accessories);
        }

        @Override
        public TestStatistics getStatistics() {
            return testStatistics;
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }

        @Override
        public SkyBlockRegion getRegion() {
            return null;
        }

        @Override
        public DungeonRun getDungeonRun() {
            return run;
        }
    }

    /** Lets a test hand in accessories whose slayer requirement a fresh profile does not meet. */
    private static final class TestStatistics extends PlayerStatistics {
        private List<SkyBlockItem> accessories = List.of();

        private TestStatistics(SkyBlockPlayer player) {
            super(player);
        }

        @Override
        public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
            return ItemStatistics.add(ItemStatistic.getOfAllBaseValues(), getAccessoryStatistics());
        }

        @Override
        public List<SkyBlockItem> getActiveAccessoryItems() {
            return accessories.isEmpty() ? super.getActiveAccessoryItems() : accessories;
        }
    }
}
