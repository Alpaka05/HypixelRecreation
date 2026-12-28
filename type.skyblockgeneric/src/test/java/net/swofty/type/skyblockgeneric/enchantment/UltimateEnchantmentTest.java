package net.swofty.type.skyblockgeneric.enchantment;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.enchantment.abstr.KillEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.*;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.ItemLore;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineHandler;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UltimateEnchantmentTest {
    private static final AnvilCombineHandler ANVIL = AnvilCombineRegistry.getHandler("ENCHANTED_BOOK");
    private static final double MOB_DAMAGE = 100;

    private TestInstance arena;
    private TestPlayer player;
    private SkyBlockMob mob;

    @BeforeAll
    static void initialize() throws IOException, ReflectiveOperationException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        parse("weapons.yml");
        parse("enchantment.yml");
        parse("pets.yml");
        register(ItemType.LEATHER_CHESTPLATE, "CHESTPLATE");
        for (CollectionCategories category : CollectionCategories.values()) setCollections(category, new CollectionCategory.ItemCollection[0]);
        setCollections(CollectionCategories.FARMING, new CollectionCategory.ItemCollection[]{
                new CollectionCategory.ItemCollection(ItemType.WHEAT, new CollectionCategory.ItemCollectionReward(5),
                        new CollectionCategory.ItemCollectionReward(10)),
                new CollectionCategory.ItemCollection(ItemType.CARROT, new CollectionCategory.ItemCollectionReward(10))});
    }

    @AfterAll
    static void unloadCollections() throws ReflectiveOperationException {
        for (CollectionCategories category : CollectionCategories.values()) collectionField().set(category, null);
    }

    /** The collections are read relative to the server directory, which tests do not run in. */
    private static void setCollections(CollectionCategories category, CollectionCategory.ItemCollection[] collections)
            throws ReflectiveOperationException {
        collectionField().set(category, new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.AIR;
            }

            @Override
            public Text getName() {
                return Text.empty();
            }

            @Override
            public ItemCollection[] getCollections() {
                return collections;
            }
        });
    }

    private static Field collectionField() throws NoSuchFieldException {
        Field field = CollectionCategories.class.getDeclaredField("category");
        field.setAccessible(true);
        return field;
    }

    @SuppressWarnings("unchecked")
    private static void parse(String file) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(Path.of("../configuration/skyblock/items", file).toFile());
        for (Map<String, Object> item : (List<Map<String, Object>>) root.get("items")) {
            ItemConfigParser.parseItem(item).register();
        }
    }

    private static void register(ItemType type, String standardType) {
        ItemConfigParser.parseItem(Map.of("id", type.name(), "material", type.name(), "rarity", "COMMON", "components",
                List.of(Map.of("id", "STANDARD_ITEM", "standard_item_type", standardType)))).register();
    }

    @BeforeEach
    void enterArena() {
        arena = new TestInstance();
        MinecraftServer.getInstanceManager().registerInstance(arena);
        arena.loadChunk(0, 0).join();
        player = newPlayer();
        mob = SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Minion", 100, EntityType.SPIDER, 1_000_000, (int) MOB_DAMAGE, 100, List.of(MobType.ARTHROPOD)));
        mob.setInstance(arena, new Pos(3, 0, 3)).join();
    }

    @AfterEach
    void leaveArena() {
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        arena.players.forEach(present -> PlayerDataService.evict(SkyBlockDomain.KEY, present.getUuid()));
        arena.players.clear();
    }

    @Test
    void anItemOnlyKeepsOneUltimate() {
        SkyBlockItem sword = enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.SHARPNESS, 5);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.CHIMERA, 1));
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SWARM, 2));

        assertEquals(Set.of(EnchantmentType.SHARPNESS, EnchantmentType.SWARM), types(sword));
    }

    @Test
    void oneForAllStandsAlone() {
        SkyBlockItem sword = enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.SHARPNESS, 5);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.CHIMERA, 1));

        SkyBlockItem book = book(EnchantmentType.ONE_FOR_ALL, 1);
        ANVIL.combineFunction().apply(sword, book);
        assertEquals(Set.of(EnchantmentType.ONE_FOR_ALL), types(sword));
        assertFalse(ANVIL.validateFunction().canApply(player, book, book(EnchantmentType.ONE_FOR_ALL, 1)));

        hold(sword);
        double base = new SkyBlockItem(ItemType.ASPECT_OF_THE_END).getAttributeHandler().getStatistics()
                .getOverall(ItemStatistic.DAMAGE);
        assertEquals(base * 6, handStatistic(ItemStatistic.DAMAGE), 0.001);

        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SHARPNESS, 5));
        assertEquals(Set.of(EnchantmentType.SHARPNESS), types(sword));
    }

    @Test
    void booksCombineTierByTier() {
        SkyBlockItem book = book(EnchantmentType.FATAL_TEMPO, 1);
        for (int level = 1; level < 5; level++) {
            SkyBlockItem same = book(EnchantmentType.FATAL_TEMPO, level);
            assertTrue(ANVIL.validateFunction().canApply(player, book, same));
            ANVIL.combineFunction().apply(book, same);
            assertEquals(level + 1, UltimateEnchantments.levelOn(book, EnchantmentType.FATAL_TEMPO));
        }
        assertFalse(ANVIL.validateFunction().canApply(player, book, book(EnchantmentType.FATAL_TEMPO, 5)));
        assertFalse(ANVIL.validateFunction().canApply(player, book(EnchantmentType.LEGION, 1), book(EnchantmentType.BANK, 1)));
    }

    @Test
    void applyingABookNeedsTheRightItemAndEnchantingLevel() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_END);
        SkyBlockItem book = book(EnchantmentType.CHIMERA, 1);

        player.enchantingLevel = 30;
        assertFalse(ANVIL.validateFunction().canApply(player, sword, book));
        player.enchantingLevel = 31;
        assertTrue(ANVIL.validateFunction().canApply(player, sword, book));
        assertFalse(ANVIL.validateFunction().canApply(player, new SkyBlockItem(ItemType.LEATHER_CHESTPLATE), book));
        assertFalse(ANVIL.validateFunction().canApply(player, sword, book(EnchantmentType.ULTIMATE_JERRY, 1)));
        assertTrue(ANVIL.validateFunction().canApply(player, new SkyBlockItem(ItemType.ASPECT_OF_THE_JERRY),
                book(EnchantmentType.ULTIMATE_JERRY, 1)));

        ANVIL.combineFunction().apply(sword, book);
        assertEquals(100, ANVIL.costFunction().getCost(sword, book, player));
        ANVIL.combineFunction().apply(sword, book);
        assertEquals(2, UltimateEnchantments.levelOn(sword, EnchantmentType.CHIMERA));
        assertFalse(ANVIL.validateFunction().canApply(player, sword, book));
    }

    @Test
    void ultimatesNeverComeFromTheEnchantmentTable() {
        List<EnchantmentType> ultimates = Arrays.stream(EnchantmentType.values()).filter(EnchantmentType::isUltimate).toList();
        assertEquals(24, ultimates.size());
        for (EnchantmentType type : ultimates) assertNull(type.getEnchFromTable(), type.name());
    }

    @Test
    void everyLevelRendersOnItsBook() {
        for (EnchantmentType type : EnchantmentType.values()) {
            if (!(type.getEnch() instanceof UltimateEnchantment ultimate)) continue;
            for (int level : ultimate.getLevelsToApply(player).levelsFromTableToApply().keySet()) {
                String lore = lore(book(type, level));
                assertTrue(lore.contains(type.getName()), lore);
                assertTrue(lore.contains("You can only have 1 Ultimate"), lore);
                assertTrue(lore.contains("Enchanting Level " + ultimate.getRequiredEnchantingLevel()), lore);
                assertFalse(lore.contains("<"), lore);
            }
        }
    }

    @Test
    void ultimatesLeadTheEnchantmentListInTheirOwnColour() {
        SkyBlockItem sword = enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.SHARPNESS, 5);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SOUL_EATER, 1));

        String lore = lore(sword);
        assertTrue(lore.indexOf("Soul Eater I") < lore.indexOf("Sharpness V"), lore);
        ItemLore rendered = new ItemLore(sword.getItemStack());
        rendered.updateLore(player);
        assertTrue(String.valueOf(rendered.getStack().get(DataComponents.LORE))
                .contains("light_purple"));
    }

    @Test
    void fatalTempoRaisesFerocityUpToTwoHundredPercent() {
        SkyBlockItem sword = enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.FATAL_TEMPO, 5);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.VICIOUS, 5));
        hold(sword);
        EnchantmentFatalTempo tempo = new EnchantmentFatalTempo();

        assertEquals(5, handStatistic(ItemStatistic.FEROCITY), 0.001);
        tempo.onDamageDealt(player, mob, 1, 5);
        assertEquals(7.5, handStatistic(ItemStatistic.FEROCITY), 0.001);
        for (int hit = 0; hit < 10; hit++) tempo.onDamageDealt(player, mob, 1, 5);
        assertEquals(15, handStatistic(ItemStatistic.FEROCITY), 0.001);

        hold(enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.VICIOUS, 5));
        assertEquals(5, handStatistic(ItemStatistic.FEROCITY), 0.001);
    }

    @Test
    void chimeraCopiesTheStatisticsOfTheActivePet() {
        SkyBlockItem pet = new SkyBlockItem(ItemType.TIGER_PET);
        pet.getAttributeHandler().setRarity(Rarity.LEGENDARY);
        pet.getAttributeHandler().getPetData().setLevel(100, Rarity.LEGENDARY);
        player.getPetData().addPet(pet);
        player.getPetData().setEnabled(ItemType.TIGER_PET, true);
        double strength = pet.getComponent(PetComponent.class).getStatistics(pet).getOverall(ItemStatistic.STRENGTH);
        assertTrue(strength > 0);
        double without = strengthOf(new SkyBlockItem(ItemType.ASPECT_OF_THE_END));

        assertEquals(without + strength * 0.2, strengthOf(enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.CHIMERA, 1)), 0.001);
        assertEquals(without + strength, strengthOf(enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.CHIMERA, 5)), 0.001);
    }

    @Test
    void soulEaterStrengthensTheNextCriticalHitOnce() {
        hold(enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.SOUL_EATER, 5));
        kill(new EnchantmentSoulEater(), 5);

        assertEquals(0, EnchantmentSoulEater.consume(player, mob, false));
        hold(new SkyBlockItem(ItemType.ASPECT_OF_THE_JERRY));
        assertEquals(0, EnchantmentSoulEater.consume(player, mob, true));
        hold(enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.SOUL_EATER, 5));
        double criticalDamage = player.getStatistics().allStatistics(player, mob).getOverall(ItemStatistic.CRITICAL_DAMAGE);
        assertEquals(10 * MOB_DAMAGE * (1 + criticalDamage / 100), EnchantmentSoulEater.consume(player, mob, true), 0.01);
        assertEquals(0, EnchantmentSoulEater.consume(player, mob, true));
    }

    @Test
    void comboCountsKillsUpToItsCap() {
        EnchantmentCombo combo = new EnchantmentCombo();
        kill(combo, 2);
        assertEquals(2, damagePercent(combo.getStatisticsOnDamage(player, mob, 2)), 0.001);
        for (int kill = 0; kill < 10; kill++) kill(combo, 2);
        assertEquals(8, damagePercent(combo.getStatisticsOnDamage(player, mob, 2)), 0.001);
    }

    @Test
    void swarmCountsTheEnemiesAround() {
        assertEquals(10, damagePercent(new EnchantmentSwarm().getStatisticsOnDamage(player, mob, 5)), 0.001);
        player.standAt = new Pos(14, 0, 14);
        assertEquals(0, damagePercent(new EnchantmentSwarm().getStatisticsOnDamage(player, mob, 5)), 0.001);
    }

    @Test
    void legionCountsPlayersWithinThirtyBlocks() {
        wear(EnchantmentType.LEGION, 5);
        assertEquals(1, armorAdditive(ItemStatistic.STRENGTH), 0.0001);

        newPlayer();
        newPlayer().standAt = new Pos(0, 0, 29);
        newPlayer().standAt = new Pos(0, 0, 31);
        assertEquals(1.01, armorAdditive(ItemStatistic.STRENGTH), 0.0001);
        assertEquals(1.01, armorAdditive(ItemStatistic.FEROCITY), 0.0001);
        assertEquals(1, armorAdditive(ItemStatistic.MAGIC_FIND), 0.0001);

        for (int index = 0; index < 30; index++) newPlayer();
        assertEquals(1.1, armorAdditive(ItemStatistic.STRENGTH), 0.0001);
    }

    @Test
    void wisdomTurnsExperienceLevelsIntoIntelligence() {
        wear(EnchantmentType.WISDOM, 5);
        player.setLevel(43);
        assertEquals(40, armorBase(ItemStatistic.INTELLIGENCE), 0.001);
        player.setLevel(500);
        assertEquals(100, armorBase(ItemStatistic.INTELLIGENCE), 0.001);
    }

    @Test
    void theTenthHitTrapsTheMobInAnInferno() throws InterruptedException {
        EnchantmentInferno inferno = new EnchantmentInferno();
        for (int hit = 0; hit < 9; hit++) inferno.onDamageDealt(player, mob, 1_000, 5);
        assertFalse(mob.isFrozen());
        inferno.onDamageDealt(player, mob, 1_000, 5);
        assertTrue(mob.isFrozen());

        float before = mob.getHealth();
        mob.scheduler().processTick();
        assertEquals(before, mob.getHealth());
        Thread.sleep(1_050);
        mob.scheduler().processTick();
        assertEquals(before - 1_000 * 2.25F / 5, mob.getHealth(), 0.5F);
    }

    @Test
    void rendPaysOutTheArrowsStuckInAMob() {
        hold(enchanted(ItemType.JUJU_SHORTBOW, EnchantmentType.REND, 5));
        EnchantmentRend.onArrowHit(player, mob, 1_000, true);
        for (int arrow = 0; arrow < 9; arrow++) EnchantmentRend.onArrowHit(player, mob, 200, false);

        float before = mob.getHealth();
        EnchantmentRend.rip(player);
        assertEquals(before - 5 * 0.25F * 1_000, mob.getHealth(), 0.5F);
        EnchantmentRend.onArrowHit(player, mob, 1_000, true);
        EnchantmentRend.rip(player);
        assertEquals(before - 5 * 0.25F * 1_000, mob.getHealth(), 0.5F);
    }

    @Test
    void duplexWeakensTheTargetAgainstFire() {
        assertEquals(1, EnchantmentDuplex.fireDamageMultiplier(mob));
        new EnchantmentDuplex().onDamageDealt(player, mob, 1, 5);
        assertEquals(1.5, EnchantmentDuplex.fireDamageMultiplier(mob), 0.0001);
    }

    @Test
    void lastStandTriggersOncePerCooldownWhenHealthDropsBelowFortyPercent() {
        wear(EnchantmentType.LAST_STAND, 5);
        player.spendVitality(50);
        float vitality = player.getVitality();

        EnchantmentLastStand.onHealthLost(player, 100, 41, 100);
        assertEquals(1, armorAdditive(ItemStatistic.DEFENSE), 0.0001);
        EnchantmentLastStand.onHealthLost(player, 41, 39, 100);
        assertEquals(1.125, armorAdditive(ItemStatistic.DEFENSE), 0.0001);
        assertEquals(vitality + 10, player.getVitality(), 0.001);
        EnchantmentLastStand.onHealthLost(player, 100, 10, 100);
        assertEquals(vitality + 10, player.getVitality(), 0.001);
    }

    @Test
    void refrigerateTurnsSpentManaIntoCappedDefense() {
        EnchantmentRefrigerate.onManaUsed(player, 1_000);
        wear(EnchantmentType.REFRIGERATE, 5);
        assertEquals(0, armorBase(ItemStatistic.DEFENSE), 0.001);
        EnchantmentRefrigerate.onManaUsed(player, 1_000);
        assertEquals(60, armorBase(ItemStatistic.DEFENSE), 0.001);
        EnchantmentRefrigerate.onManaUsed(player, 5_000);
        assertEquals(150, armorBase(ItemStatistic.DEFENSE), 0.001);
    }

    @Test
    void bankSavesCoinsAddingUpOverThePieces() {
        assertEquals(1, EnchantmentBank.lostShare(player));
        wear(EnchantmentType.BANK, 3);
        assertEquals(0.7, EnchantmentBank.lostShare(player), 0.0001);
        player.armor = new SkyBlockItem[]{player.armor[0], player.armor[0], player.armor[0], player.armor[0]};
        assertEquals(0, EnchantmentBank.lostShare(player), 0.0001);
    }

    @Test
    void ultimateWiseCutsTheManaCostOfItsItem() {
        SkyBlockItem sword = enchanted(ItemType.ASPECT_OF_THE_END, EnchantmentType.ULTIMATE_WISE, 5);
        assertEquals(25, EnchantmentUltimateWise.reduceManaCost(sword, 50));
        assertEquals(50, EnchantmentUltimateWise.reduceManaCost(new SkyBlockItem(ItemType.ASPECT_OF_THE_END), 50));
        assertTrue(lore(sword).contains("Mana Cost: 25"), lore(sword));
    }

    @Test
    void ultimateJerryMultipliesTheBaseDamage() {
        hold(enchanted(ItemType.ASPECT_OF_THE_JERRY, EnchantmentType.ULTIMATE_JERRY, 5));
        assertEquals(51, handStatistic(ItemStatistic.DAMAGE), 0.001);
    }

    @Test
    void theOneOnlyCountsMaxedCollections() {
        player.getCollection().set(ItemType.WHEAT, 10);
        player.getCollection().set(ItemType.CARROT, 9);
        ItemStatistics statistics = new EnchantmentTheOne().getStatistics(player, 5);
        assertEquals(1, statistics.getBase(ItemStatistic.HEALTH), 0.001);
        assertEquals(0.2, statistics.getBase(ItemStatistic.STRENGTH), 0.001);
    }

    @Test
    void habaneroTacticsIsCraftable() {
        SkyBlockItem result = new SkyBlockItem(ItemType.ENCHANTED_BOOK).getComponent(CraftableComponent.class)
                .getRecipes().getFirst().getResult();
        assertEquals(4, UltimateEnchantments.levelOn(result, EnchantmentType.HABANERO_TACTICS));
    }

    private void kill(KillEventEnchant enchantment, int level) {
        enchantment.onMobKilled(player, mob, level);
    }

    private void hold(SkyBlockItem item) {
        player.setItemInMainHand(item.getItemStack());
    }

    private void wear(EnchantmentType type, int level) {
        player.armor = new SkyBlockItem[]{enchanted(ItemType.LEATHER_CHESTPLATE, type, level)};
    }

    private double strengthOf(SkyBlockItem held) {
        hold(held);
        return handStatistic(ItemStatistic.STRENGTH);
    }

    private double handStatistic(ItemStatistic statistic) {
        return player.getStatistics().mainHandStatistics(player, mob).getOverall(statistic);
    }

    private double armorAdditive(ItemStatistic statistic) {
        return armorStatistics().getAdditive(statistic);
    }

    private double armorBase(ItemStatistic statistic) {
        return armorStatistics().getBase(statistic);
    }

    private ItemStatistics armorStatistics() {
        PlayerItemOrigin.getFromCache(player.getUuid()).cache()
                .put(PlayerItemOrigin.CHESTPLATE, player.armor[0]);
        return player.getStatistics().wornArmorStatistics(type -> type == ItemType.LEATHER_CHESTPLATE);
    }

    private static double damagePercent(ItemStatistics statistics) {
        return (statistics.getAdditive(ItemStatistic.DAMAGE) - 1) * 100;
    }

    private String lore(SkyBlockItem item) {
        ItemLore lore = new ItemLore(item.getItemStack());
        lore.updateLore(player);
        ItemStack stack = lore.getStack();
        StringBuilder plain = new StringBuilder();
        stack.get(DataComponents.LORE).forEach(line -> plain.append(
                PlainTextComponentSerializer.plainText().serialize(line)).append('\n'));
        return plain.toString();
    }

    private static Set<EnchantmentType> types(SkyBlockItem item) {
        Set<EnchantmentType> types = new HashSet<>();
        item.getAttributeHandler().getEnchantments().forEach(enchantment -> types.add(enchantment.type()));
        return types;
    }

    private static SkyBlockItem book(EnchantmentType type, int level) {
        return new SkyBlockEnchantment(type, level).asBook();
    }

    private static SkyBlockItem enchanted(ItemType item, EnchantmentType type, int level) {
        SkyBlockItem enchanted = new SkyBlockItem(item);
        enchanted.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, level));
        return enchanted;
    }

    private TestPlayer newPlayer() {
        TestPlayer created = new TestPlayer(arena);
        PlayerDataService.store(SkyBlockDomain.KEY, created.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(created.getUuid(), UUID.randomUUID()));
        arena.players.add(created);
        return created;
    }

    private static final class TestInstance extends InstanceContainer {
        private final Set<Player> players = new HashSet<>();

        private TestInstance() {
            super(UUID.randomUUID(), DimensionType.OVERWORLD);
        }

        @Override
        public Set<Player> getPlayers() {
            return players;
        }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance arena;
        private SkyBlockItem[] armor = {};
        private Pos standAt = Pos.ZERO;
        private int enchantingLevel = 50;
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                return ItemStatistic.getOfAllBaseValues();
            }
        };

        private TestPlayer(Instance arena) {
            super(new GameProfile(UUID.randomUUID(), "UltimateTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.arena = arena;
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public Instance getInstance() {
            return arena;
        }

        @Override
        public Pos getPosition() {
            return standAt == null ? Pos.ZERO : standAt;
        }

        @Override
        public SkyBlockItem[] getArmor() {
            return armor;
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return category == SkillCategories.ENCHANTING ? enchantingLevel : 0;
                }
            };
        }
    }
}
