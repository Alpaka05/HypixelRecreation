package net.swofty.type.skyblockgeneric.item.upgrade;

import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import java.util.HashMap;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.tag.Tag;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.ItemLore;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.EssenceRequirement;
import net.swofty.type.skyblockgeneric.item.crafting.ShapelessRecipe;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.text.LoreText;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ItemModifierTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        loadReforge("epic.yml");
        for (File file : YamlFileUtils.getYamlFiles(CONFIGURATION.resolve("items").toFile())) {
            Object items = YamlFileUtils.loadYaml(file).get("items");
            if (items != null) ((List<Map<String, Object>>) items).forEach(ItemConfigParser::parseItem);
        }
        ItemUpgradeCosts.load(CONFIGURATION.resolve("item_upgrades.yml").toFile());
    }

    /** ReforgeLoader only reads from a directory relative to the server, not to the module the tests run in. */
    @SuppressWarnings("unchecked")
    private static void loadReforge(String file) throws ReflectiveOperationException {
        Method load = ReforgeLoader.class.getDeclaredMethod("loadFromFile", File.class);
        load.setAccessible(true);
        Reforge reforge = (Reforge) load.invoke(null, CONFIGURATION.resolve("reforges").resolve(file).toFile());
        Field loaded = ReforgeLoader.class.getDeclaredField("LOADED_REFORGES");
        loaded.setAccessible(true);
        ((Map<String, Reforge>) loaded.get(null)).put(reforge.getId(), reforge);
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner the data is not written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanup() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private SkyBlockItem combine(SkyBlockItem target, ItemType modifier) {
        return AnvilCombineRegistry.combine(player, target, new SkyBlockItem(modifier));
    }

    private SkyBlockItem combine(SkyBlockItem target, ItemType modifier, int times) {
        for (int i = 0; i < times; i++) {
            target = combine(target, modifier);
            assertNotNull(target, modifier + " number " + (i + 1));
        }
        return target;
    }

    private double held(SkyBlockItem item, ItemStatistic statistic) {
        player.getInventory().setItemStack(player.getHeldSlot(), item.getItemStack());
        return player.getStatistics().mainHandStatistics(null, null).getOverall(statistic);
    }

    private static List<String> abilities(SkyBlockItem item) {
        return AbilityComponent.of(item).stream().map(RegisteredAbility::getId).toList();
    }

    @Test
    void booksRaiseTheFinalWeaponStatisticsAndSurviveSaving() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        double strength = held(sword, ItemStatistic.STRENGTH);
        double damage = held(sword, ItemStatistic.DAMAGE);

        assertNull(combine(sword, ItemType.FUMING_POTATO_BOOK), "ten Hot Potato Books come first");
        sword = combine(sword, ItemType.HOT_POTATO_BOOK, 10);
        assertNull(combine(sword, ItemType.HOT_POTATO_BOOK));
        sword = combine(sword, ItemType.FUMING_POTATO_BOOK, 5);
        assertNull(combine(sword, ItemType.FUMING_POTATO_BOOK));
        sword = combine(sword, ItemType.THE_ART_OF_WAR);
        assertNull(combine(sword, ItemType.THE_ART_OF_WAR));
        assertNull(combine(sword, ItemType.THE_ART_OF_PEACE));

        SkyBlockItem reloaded = new SkyBlockItem(sword.getItemStack());
        assertEquals(strength + 35, held(reloaded, ItemStatistic.STRENGTH), 1e-6);
        assertEquals(damage + 30, held(reloaded, ItemStatistic.DAMAGE), 1e-6);
    }

    @Test
    void theArtOfPeaceRaisesTheHealthOfWornArmor() {
        SkyBlockItem chestplate = new SkyBlockItem(ItemType.CRIMSON_CHESTPLATE);
        SkyBlockItem upgraded = combine(chestplate, ItemType.THE_ART_OF_PEACE);
        assertNull(combine(upgraded, ItemType.THE_ART_OF_PEACE));
        assertNull(combine(chestplate, ItemType.THE_ART_OF_WAR));

        KuudraTier.BASIC.addCompletion(player);
        PlayerItemOrigin.getFromCache(player.getUuid()).put(PlayerItemOrigin.CHESTPLATE, upgraded);
        assertEquals(230 + 40, player.getStatistics().wornArmorStatistics(type -> type == ItemType.CRIMSON_CHESTPLATE)
                .getOverall(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void recombobulatingRaisesReforgesOnceAndSkipsPets() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        sword.getAttributeHandler().setReforge("epic");
        double before = held(sword, ItemStatistic.STRENGTH);
        SkyBlockItem recombobulated = combine(sword, ItemType.RECOMBOBULATOR_3000);

        assertEquals(Rarity.MYTHIC, recombobulated.getAttributeHandler().getEffectiveRarity());
        assertEquals(before + 10, held(recombobulated, ItemStatistic.STRENGTH), 1e-6);
        assertNull(combine(recombobulated, ItemType.RECOMBOBULATOR_3000));
        assertNull(combine(new SkyBlockItem(ItemType.TIGER_PET), ItemType.RECOMBOBULATOR_3000));
        assertNull(combine(new SkyBlockItem(ItemType.TIGER_PET, 2), ItemType.RECOMBOBULATOR_3000));
    }

    @Test
    void recombobulatedAccessoriesGrantMoreMagicalPowerAndCanBeEnriched() {
        SkyBlockItem epic = Arrays.stream(ItemType.values())
                .filter(type -> type.rarity == Rarity.EPIC).map(SkyBlockItem::new)
                .filter(item -> item.hasComponent(AccessoryComponent.class)).findFirst().orElseThrow();
        assertNull(combine(epic, ItemType.STRENGTH_ENRICHMENT));
        player.getAccessoryBag().setInSlot(0, epic);
        assertEquals(12, player.getMagicalPower());

        SkyBlockItem legendary = combine(epic, ItemType.RECOMBOBULATOR_3000);
        player.getAccessoryBag().setInSlot(0, legendary);
        assertEquals(16, player.getMagicalPower());

        SkyBlockItem enriched = combine(legendary, ItemType.STRENGTH_ENRICHMENT);
        assertNull(combine(enriched, ItemType.STRENGTH_ENRICHMENT));
        assertNull(combine(enriched, ItemType.ACCESSORY_ENRICHMENT), "one enrichment per accessory");
        assertEquals(0, ItemModifier.statisticsOf(enriched).getOverall(ItemStatistic.STRENGTH));
        assertEquals(1, player.getTuningPoints());
        player.getAccessoryBag().setInSlot(0, enriched);
        assertEquals(2, player.getTuningPoints());
    }

    @Test
    void witherScrollsMergeIntoWitherImpact() {
        SkyBlockItem blade = new SkyBlockItem(ItemType.HYPERION);
        assertTrue(abilities(blade).isEmpty());
        blade = combine(blade, ItemType.IMPLOSION_SCROLL);
        blade = combine(blade, ItemType.WITHER_SHIELD_SCROLL);
        assertNull(combine(blade, ItemType.WITHER_SHIELD_SCROLL));
        assertEquals(List.of("IMPLOSION", "WITHER_SHIELD"), abilities(blade));
        assertEquals(List.of("WITHER_IMPACT"), abilities(combine(blade, ItemType.SHADOW_WARP_SCROLL)));
        assertNull(combine(new SkyBlockItem(ItemType.ASPECT_OF_THE_END), ItemType.IMPLOSION_SCROLL));
    }

    @Test
    void masterStarsNeedFiveStarsTheRightOrderAndLevels() {
        SkyBlockItem blade = new SkyBlockItem(ItemType.HYPERION);
        player.setLevel(1000);
        assertNull(combine(blade, ItemType.FIRST_MASTER_STAR));
        blade.getAttributeHandler().setUpgradeLevel(5);
        assertNull(combine(blade, ItemType.SECOND_MASTER_STAR));
        SkyBlockItem first = combine(blade, ItemType.FIRST_MASTER_STAR);
        assertEquals(700, player.getLevel());
        assertEquals("✪✪✪✪✪➋", ItemUpgrades.stars(combine(first, ItemType.SECOND_MASTER_STAR)).plain());
        assertEquals(350, player.getLevel());
        SkyBlockItem second = combine(first, ItemType.SECOND_MASTER_STAR);
        assertNull(combine(second, ItemType.THIRD_MASTER_STAR), "not enough levels");

        ItemStatistics extra = ItemStatistics.empty().addBase(ItemStatistic.INTELLIGENCE, 100D);
        assertEquals(DungeonStatistics.boost(blade, extra, 0).getBase(ItemStatistic.INTELLIGENCE),
                DungeonStatistics.boost(second, extra, 0, 0, false).getBase(ItemStatistic.INTELLIGENCE), 1e-9);
        assertEquals(second.getAttributeHandler().getStatistics().getBase(ItemStatistic.STRENGTH) / 1.1 * (1 + 0.5 + 0.1 + 0.1),
                DungeonStatistics.boost(second, second.getAttributeHandler().getStatistics(), 0, 0, true)
                        .getBase(ItemStatistic.STRENGTH), 1e-6);
    }

    @Test
    void tunersAndDisintegratorsChangeTheAbilityOfTheItem() {
        SkyBlockItem aspect = combine(new SkyBlockItem(ItemType.ASPECT_OF_THE_END), ItemType.TRANSMISSION_TUNER, 4);
        assertNull(combine(aspect, ItemType.TRANSMISSION_TUNER));
        assertTrue(AbilityComponent.of(aspect).getFirst().getDescription().apply(player, aspect).contains("12 blocks"));

        SkyBlockItem wand = combine(new SkyBlockItem(ItemType.FIRE_VEIL_WAND), ItemType.MANA_DISINTEGRATOR, 10);
        assertNull(combine(wand, ItemType.MANA_DISINTEGRATOR));
        assertEquals(270, ItemModifier.reducedManaCost(wand, 300));
    }

    @Test
    void silexRaisesEfficiencyFromFiveToTen() {
        SkyBlockItem pickaxe = new SkyBlockItem(ItemType.DIAMOND_PICKAXE);
        pickaxe.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.EFFICIENCY, 4));
        assertNull(combine(pickaxe, ItemType.SIL_EX));
        pickaxe.getAttributeHandler().removeEnchantment(EnchantmentType.EFFICIENCY);
        pickaxe.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.EFFICIENCY, 5));
        pickaxe = combine(pickaxe, ItemType.SIL_EX, 5);
        assertEquals(10, pickaxe.getAttributeHandler().getEnchantment(EnchantmentType.EFFICIENCY).level());
        assertNull(combine(pickaxe, ItemType.SIL_EX));
    }

    @Test
    void craftingWithTheMergerAddsEtherwarpAndKeepsTheModifiers() {
        SkyBlockItem aspect = combine(new SkyBlockItem(ItemType.ASPECT_OF_THE_END), ItemType.THE_ART_OF_WAR);
        ItemStack[] grid = new ItemStack[9];
        Arrays.fill(grid, ItemStack.AIR);
        grid[0] = new SkyBlockItem(ItemType.ETHERWARP_MERGER).getItemStack();
        grid[1] = new SkyBlockItem(ItemType.ETHERWARP_CONDUIT).getItemStack();
        grid[2] = aspect.getItemStack();

        List<SkyBlockRecipe<?>> recipes = new SkyBlockItem(ItemType.ETHERWARP_MERGER)
                .getComponent(CraftableComponent.class).getRecipes();
        recipes.forEach(SkyBlockRecipe::init);
        SkyBlockRecipe<?> recipe = SkyBlockRecipe.parseRecipe(grid);
        ShapelessRecipe.CACHED_RECIPES.removeAll(recipes);
        assertNotNull(recipe);
        SkyBlockItem merged = recipe.getResultOf(grid);
        assertEquals(List.of("INSTANT_TRANSMISSION", "ETHER_TRANSMISSION"), abilities(merged));
        assertEquals(1, ItemModifier.THE_ART_OF_WAR.countOn(merged));
        assertEquals(List.of("INSTANT_TRANSMISSION_VOID"), abilities(new SkyBlockItem(ItemType.ASPECT_OF_THE_VOID)));
    }

    @Test
    void upgradingAToolKeepsTheBreakingPowerOfTheBetterOne() {
        int breakingPower = new SkyBlockItem(ItemType.DIAMOND_PICKAXE).getAttributeHandler().getBreakingPower();
        SkyBlockItem crafted = new SkyBlockItem(ItemType.DIAMOND_PICKAXE);
        crafted.copyModifiersFrom(new SkyBlockItem(ItemType.WOODEN_PICKAXE));
        assertTrue(breakingPower > new SkyBlockItem(ItemType.WOODEN_PICKAXE).getAttributeHandler().getBreakingPower());
        assertEquals(breakingPower, crafted.getAttributeHandler().getBreakingPower());
    }

    @Test
    void dungeonItemsAreBoostedByCatacombsLevelAndStars() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        ItemStatistics plain = sword.getAttributeHandler().getStatistics();
        assertSame(plain, DungeonStatistics.boost(sword, plain, 50));

        assertEquals(new EssenceRequirement("DRAGON", 150), ItemUpgrades.dungeonConversion(sword).requirementData());
        sword.getAttributeHandler().setDungeonized(true);
        assertNull(ItemUpgrades.dungeonConversion(sword));
        sword.getAttributeHandler().setUpgradeLevel(5);
        ItemStatistics starred = sword.getAttributeHandler().getStatistics().addBase(ItemStatistic.DAMAGE, 30D);
        assertEquals(225 * 1.1 + 30, starred.getOverall(ItemStatistic.DAMAGE), 1e-6);
        assertEquals((225 + 30) * (1 + 0.5 + 4.85),
                DungeonStatistics.boost(sword, starred, 50).getOverall(ItemStatistic.DAMAGE), 1e-6);
        assertEquals((225 + 30) * (1 + 0.5 + 0.1),
                DungeonStatistics.boost(sword, starred, 0).getOverall(ItemStatistic.DAMAGE), 1e-6);
    }

    @Test
    void starCostsComeFromTheItemApiUnlessTheItemHasItsOwn() {
        assertEquals(new EssenceRequirement("WITHER", 150), ItemUpgrades.next(new SkyBlockItem(ItemType.HYPERION))
                .requirements().getFirst().requirementData());
        assertNotNull(new SkyBlockItem(ItemType.CRIMSON_HELMET).getComponent(UpgradesComponent.class).getPrestige());
        for (ItemType type : ItemType.values()) {
            SkyBlockItem item = new SkyBlockItem(type);
            if (!item.hasComponent(UpgradesComponent.class)) continue;
            item.getComponent(UpgradesComponent.class).getLevels().stream()
                    .flatMap(level -> level.requirements().stream())
                    .filter(requirement -> requirement.requirementData() instanceof EssenceRequirement)
                    .forEach(requirement -> assertNotNull(
                            Essence.byName(((EssenceRequirement) requirement.requirementData()).essence()), type.name()));
        }
    }

    @Test
    void powerScrollsBuffOnUseAndOnlyOneFitsOnAnItem() {
        SkyBlockItem dagger = combine(new SkyBlockItem(ItemType.FIREDUST_DAGGER), ItemType.JASPER_POWER_SCROLL);
        dagger = combine(dagger, ItemType.OPAL_POWER_SCROLL);
        assertEquals(0, ItemModifier.JASPER_POWER_SCROLL.countOn(dagger));
        PowerScrolls.trigger(player, dagger);
        assertTrue(player.getStatistics().hasActiveStatistic(ItemType.OPAL_POWER_SCROLL.getDisplayName()));
        assertFalse(player.getStatistics().hasActiveStatistic(ItemType.JASPER_POWER_SCROLL.getDisplayName()));
        assertNull(combine(new SkyBlockItem(ItemType.CRIMSON_HELMET), ItemType.OPAL_POWER_SCROLL));
    }

    @Test
    void theUpgradesAreVisibleOnTheItem() throws ReflectiveOperationException {
        SkyBlockItem blade = new SkyBlockItem(ItemType.HYPERION);
        blade.getAttributeHandler().setUpgradeLevel(5);
        blade.getAttributeHandler().setRecombobulated(true);
        blade = combine(combine(blade, ItemType.HOT_POTATO_BOOK), ItemType.THE_ART_OF_WAR);
        blade = combine(combine(blade, ItemType.IMPLOSION_SCROLL), ItemType.BOOK_OF_STATS);
        LoreText lore = new LoreText(blade, null);
        render("fillStatistics", lore, blade.getAttributeHandler().getEffectiveRarity());
        render("fillAbilities", lore);
        render("fillStatsBook", lore);
        List<String> lines = lore.render().stream().map(Text::plain).toList();
        assertTrue(lines.contains("Strength: +172 (+2) [+5] (+251.2)"), lines.toString());
        assertTrue(lines.contains("Deals 10,000 damage to nearby enemies."), lines.toString());
        assertTrue(lines.contains("Intelligence: +385 (+560)"), lines.toString());
        assertTrue(lines.contains("Kills: 0"), lines.toString());
    }

    /** Only the parts of the lore in question, the whole of it needs the collections of a running server. */
    private static void render(String part, Object... arguments) throws ReflectiveOperationException {
        Method method = Arrays.stream(ItemLore.class.getDeclaredMethods())
                .filter(candidate -> candidate.getName().equals(part)).findFirst().orElseThrow();
        method.setAccessible(true);
        method.invoke(null, arguments);
    }

    @Test
    void essenceDropsBecomeCurrency() {
        player.addAndUpdateItem(new SkyBlockItem(ItemType.ICE_ESSENCE, 8));
        assertEquals(8, Essence.ICE.get(player));
        assertEquals(0, player.getAmountInInventory(ItemType.ICE_ESSENCE));
    }

    @Test
    void itemsSavedBeforeTheUpgradeAttributesExistedStillLoad() {
        ItemStack stack = new SkyBlockItem(ItemType.HYPERION).getItemStack()
                .withTag(Tag.String("applied_upgrades"), null)
                .withTag(Tag.String("dungeonized"), null)
                .withTag(Tag.String("stats_book"), null);
        assertTrue(new SkyBlockItem(stack).getAttributeHandler().getAppliedUpgrades().isEmpty());
        SkyBlockItem unknown = new SkyBlockItem(stack.withTag(Tag.String("applied_upgrades"), "REMOVED_ITEM:3,WET_BOOK:2"));
        assertEquals(Map.of(ItemType.WET_BOOK, 2), unknown.getAttributeHandler().getAppliedUpgrades());
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "UpgradeTest"), new PlayerConnection() {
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
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Double getRaw(SkillCategories category) {
                    return 0D;
                }

                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return category == SkillCategories.COMBAT ? 60 : 0;
                }

                @Override
                public void increase(SkyBlockPlayer player, SkillCategories category, Double value, double bonusWisdom,
                                     SkyBlockMob source) {
                }
            };
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
