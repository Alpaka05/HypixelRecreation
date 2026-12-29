package net.swofty.type.skyblockgeneric.item.set;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.ItemLore;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmorBonusTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private static final List<ItemType> ARMOR = new ArrayList<>();
    private static final Set<String> NOT_COMBAT = Set.of("FARM_SUIT", "PUMPKIN", "PROSPECTING", "MINER_OUTFIT", "MINERS_OUTFIT");
    private TestPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        stubCollections();
        for (File file : YamlFileUtils.getYamlFiles(CONFIGURATION.resolve("items").toFile())) {
            boolean armor = file.getParentFile().getName().equals("armor");
            for (Map<String, Object> item : items(file)) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
                if (armor) ARMOR.add(ItemType.valueOf(String.valueOf(item.get("id"))));
            }
        }
    }

    /** The loaders read from the server's working directory; item lore only needs to know that nothing is a collection. */
    private static void stubCollections() throws ReflectiveOperationException {
        Field category = CollectionCategories.class.getDeclaredField("category");
        category.setAccessible(true);
        for (CollectionCategories value : CollectionCategories.values()) category.set(value, new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.STONE;
            }

            @Override
            public Text getName() {
                return Text.literal(value.name());
            }

            @Override
            public ItemCollection[] getCollections() {
                return new ItemCollection[0];
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(File file) throws Exception {
        Object items = YamlFileUtils.loadYaml(file).get("items");
        return items == null ? List.of() : (List<Map<String, Object>>) items;
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        player.joined = 0;
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private void wear(ItemType... pieces) {
        for (ItemType piece : pieces) wear(new SkyBlockItem(piece));
    }

    private void wear(SkyBlockItem piece) {
        String type = piece.getAttributeHandler().getTypeAsString();
        PlayerItemOrigin origin = type.contains("CHESTPLATE") || type.contains("COAT") ? PlayerItemOrigin.CHESTPLATE
                : type.contains("LEGGINGS") ? PlayerItemOrigin.LEGGINGS
                : type.contains("BOOTS") ? PlayerItemOrigin.BOOTS : PlayerItemOrigin.HELMET;
        origin.setStack(player, piece.getItemStack());
        PlayerItemOrigin.getFromCache(player.getUuid()).put(origin, piece);
    }

    private void wearSet(String set) {
        for (String piece : List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS")) wear(ItemType.valueOf(set + "_" + piece));
    }

    private void reachCombatLevel50() {
        player.combatLevel = 50;
    }

    private double stat(ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    private static SlayerMinionMob mob(EntityType entity, MobType... types) {
        return SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Test Mob", 100, entity, 1_000_000, 100, 100, List.of(types)));
    }

    @Test
    void piecesWithoutTheirRequirementGiveNothing() {
        double naked = stat(ItemStatistic.DEFENSE);
        wearSet("SUPERIOR_DRAGON");
        assertEquals(naked, stat(ItemStatistic.DEFENSE), 1e-6);
        assertEquals(null, player.getArmorSet());

        reachCombatLevel50();
        assertEquals(ArmorSetRegistry.SUPERIOR_DRAGON, player.getArmorSet());
        assertEquals((naked + 600) * 1.05, stat(ItemStatistic.DEFENSE), 1e-6);
    }

    @Test
    void youngBloodNeedsMoreThanHalfHealthAndRaisesTheCap() {
        reachCombatLevel50();
        double naked = stat(ItemStatistic.SPEED);
        wearSet("YOUNG_DRAGON");
        player.setHealth(player.getMaxHealth());
        assertEquals(naked + 150, stat(ItemStatistic.SPEED), 1e-6);
        assertEquals(100, ArmorSetEffectDispatcher.getSpeedCapBonus(player));
        player.setHealth(player.getMaxHealth() / 4);
        assertEquals(naked + 80, stat(ItemStatistic.SPEED), 1e-6);
    }

    @Test
    void protectiveBloodGrowsWithMissingHealth() {
        reachCombatLevel50();
        wearSet("PROTECTOR_DRAGON");
        player.setHealth(player.getMaxHealth());
        double healthy = stat(ItemStatistic.DEFENSE);
        player.setHealth(player.getMaxHealth() / 2);
        assertEquals(healthy + 300, stat(ItemStatistic.DEFENSE), 1e-6);
    }

    @Test
    void oldBloodStrengthensGrowthAndProtection() {
        reachCombatLevel50();
        wearSet("OLD_DRAGON");
        double health = stat(ItemStatistic.HEALTH);
        double defense = stat(ItemStatistic.DEFENSE);
        SkyBlockItem helmet = new SkyBlockItem(ItemType.OLD_DRAGON_HELMET);
        helmet.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.GROWTH, 5));
        helmet.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.PROTECTION, 5));
        wear(helmet);
        assertEquals(health + 75 + 50, stat(ItemStatistic.HEALTH), 1e-6);
        assertEquals(defense + 20 + 10, stat(ItemStatistic.DEFENSE), 1e-6);
    }

    @Test
    void theWardenHelmetTurnsSpeedIntoDamage() {
        SlayerMinionMob mob = mob(EntityType.ZOMBIE, MobType.UNDEAD);
        wear(ItemType.WARDEN_HELMET);
        assertEquals(50, stat(ItemStatistic.SPEED), 1e-6);
        assertEquals(140, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, mob, 100), 1e-3);
    }

    @Test
    void mastiffConsumesVitalityToHeal() {
        wearSet("MASTIFF");
        player.setHealth(200);
        float vitality = player.getVitality();
        SlayerMinionMob mob = mob(EntityType.WOLF, MobType.ANIMAL);
        assertEquals(90, ArmorSetEffectDispatcher.modifyIncomingDamage(player, mob, 100), 1e-3);
        assertEquals(350, player.getHealth(), 1e-3);
        assertEquals(vitality - 5, player.getVitality(), 1e-3);
        ArmorSetEffectDispatcher.modifyIncomingDamage(player, mob, 100);
        assertEquals(350, player.getHealth(), 1e-3);
    }

    @Test
    void growthCollectsHealthOnEveryPiece() {
        wearSet("GROWTH");
        double before = stat(ItemStatistic.HEALTH);
        SlayerMinionMob mob = mob(EntityType.ZOMBIE, MobType.UNDEAD);
        ArmorSetEffectDispatcher.onMobKill(player, mob);
        ArmorSetEffectDispatcher.onMobKill(player, mob);
        assertEquals(before + 4, stat(ItemStatistic.HEALTH), 1e-6);
        assertEquals(1, new SkyBlockItem(player.getBoots()).getAttributeHandler().getPieceBonusProgress());
    }

    @Test
    void werewolfStacksDefensePerFerocityStrike() {
        wearSet("WEREWOLF");
        double before = stat(ItemStatistic.DEFENSE);
        for (int strike = 0; strike < 12; strike++) {
            ArmorSetEffectDispatcher.onFerocity(player, mob(EntityType.WOLF, MobType.ANIMAL));
        }
        assertEquals(before + 500, stat(ItemStatistic.DEFENSE), 1e-6);
    }

    @Test
    void boneShieldNullifiesThreeHits() {
        wear(ItemType.SKELETON_HELMET);
        SlayerMinionMob mob = mob(EntityType.ZOMBIE, MobType.UNDEAD);
        for (int hit = 0; hit < 3; hit++) assertEquals(0, ArmorSetEffectDispatcher.modifyIncomingDamage(player, mob, 50));
        assertEquals(50, ArmorSetEffectDispatcher.modifyIncomingDamage(player, mob, 50));
    }

    @Test
    void mithrilCoatCapsASingleHit() {
        wear(ItemType.MITHRIL_COAT);
        assertEquals(player.getMaxHealth() * 0.4, ArmorSetEffectDispatcher.modifyIncomingDamage(player,
                mob(EntityType.ZOMBIE, MobType.UNDEAD), 1_000_000), 1e-2);
    }

    @Test
    void dungeonArmorNeedsItsCatacombsProgress() {
        wearSet("SKELETON_MASTER");
        SlayerMinionMob mob = mob(EntityType.ZOMBIE, MobType.UNDEAD);
        assertEquals(1, ArmorSetEffectDispatcher.getArrowDamageMultiplier(player, mob), 1e-9);
        player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, player.getDungeonData().getSelectedClass(), 10_000_000, 0);
        assertEquals(1.2 * 1.25, ArmorSetEffectDispatcher.getArrowDamageMultiplier(player, mob), 1e-9);
    }

    @Test
    void theGoldenBonzoHeadDoublesOnFloorOne() {
        player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, player.getDungeonData().getSelectedClass(), 1, 0);
        double naked = stat(ItemStatistic.HEALTH);
        wear(ItemType.GOLD_BONZO_HEAD);
        assertEquals(naked + 20, stat(ItemStatistic.HEALTH), 1e-6);
        player.run = new DungeonRun(UUID.randomUUID(), CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, System.currentTimeMillis());
        assertEquals(naked + 40, stat(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void lordArmorGrowsEveryMinuteOfTheRun() {
        player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, player.getDungeonData().getSelectedClass(), 100_000_000, 0);
        wearSet("SKELETON_LORD");
        double before = stat(ItemStatistic.STRENGTH);
        player.run = new DungeonRun(UUID.randomUUID(), CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, System.currentTimeMillis() - 5 * 60_000);
        assertEquals(before + 25, stat(ItemStatistic.STRENGTH), 1e-6);
    }

    @Test
    void golemArmorIgnoresKnockbackAndEmeraldArmorIsRecognized() {
        assertEquals(1, ArmorSetEffectDispatcher.getKnockbackMultiplier(player));
        wearSet("GOLEM_ARMOR");
        assertEquals(0, ArmorSetEffectDispatcher.getKnockbackMultiplier(player));
        wearSet("EMERALD_ARMOR");
        assertEquals(ArmorSetRegistry.EMERALD, player.getArmorSet());
    }

    @Test
    void singlePiecesDoNotReplaceTheWornSet() {
        wearSet("MASTIFF");
        assertEquals(ArmorSetRegistry.MASTIFF, player.getArmorSet());
        wear(ItemType.ZOMBIE_HAT);
        assertEquals(null, player.getArmorSet());
    }

    @Test
    void endermanBulwarkCountsKillsOnThePieces() {
        wearSet("FINAL_DESTINATION");
        SlayerMinionMob enderman = mob(EntityType.ENDERMAN, MobType.ENDER);
        ArmorSetEffectDispatcher.onMobKill(player, enderman);
        assertEquals(1, new SkyBlockItem(player.getHelmet()).getAttributeHandler().getPieceBonusProgress());
        SkyBlockItem helmet = new SkyBlockItem(ItemType.FINAL_DESTINATION_HELMET);
        helmet.getAttributeHandler().setPieceBonusProgress(200_000);
        float before = ArmorSetEffectDispatcher.modifyIncomingDamage(player, enderman, 1_000);
        wear(helmet);
        assertTrue(ArmorSetEffectDispatcher.modifyIncomingDamage(player, enderman, 1_000) < before);
        assertEquals(1_000, ArmorSetEffectDispatcher.modifyIncomingDamage(player, mob(EntityType.ZOMBIE, MobType.UNDEAD), 1_000));
    }

    @Test
    void onlyArmorWithoutWorkingAbilityIsUnfinished() {
        List<ItemType> unfinished = ARMOR.stream()
                .filter(type -> !NOT_COMBAT.contains(type.name().substring(0, type.name().lastIndexOf('_'))))
                .filter(type -> new SkyBlockItem(type).hasComponent(NotFinishedYetComponent.class)).toList();
        assertEquals(List.of(ItemType.NECROMANCER_LORD_BOOTS, ItemType.NECROMANCER_LORD_CHESTPLATE,
                        ItemType.NECROMANCER_LORD_HELMET, ItemType.NECROMANCER_LORD_LEGGINGS, ItemType.PRECURSOR_EYE),
                unfinished.stream().sorted(Comparator.comparing(ItemType::name)).toList());
    }

    @Test
    @SuppressWarnings("unchecked")
    void everyUnlockedArmorRecipeExists() throws Exception {
        int unlocks = 0;
        for (File file : YamlFileUtils.getYamlFiles(CONFIGURATION.resolve("collections").toFile())) {
            for (Map<String, Object> collection : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("collections")) {
                for (Map<String, Object> tier : (List<Map<String, Object>>) collection.get("rewards")) {
                    for (Map<String, Object> reward : (List<Map<String, Object>>) tier.get("rewards")) {
                        if (!"RECIPE_UNLOCK".equals(reward.get("type"))) continue;
                        ItemType type = ItemType.valueOf(String.valueOf(((Map<String, Object>) reward.get("data")).get("unlockedItemType")));
                        if (!ARMOR.contains(type)) continue;
                        unlocks++;
                        assertFalse(new SkyBlockItem(type).getComponent(CraftableComponent.class).getRecipes().isEmpty(), type.name());
                    }
                }
            }
        }
        assertTrue(unlocks > 50);
    }

    @Test
    void loreShowsBonusesAndUnmetRequirements() {
        assertTrue(ArmorSetRegistry.getArmorSets(ItemType.PRIMORDIAL_HELMET).getFirst().getEffects().stream()
                .anyMatch(effect -> effect.getName().equals("Radioactive")));
        SkyBlockItem helmet = new SkyBlockItem(ItemType.SUPERIOR_DRAGON_HELMET);
        var lore = new ItemLore(helmet.getItemStack());
        lore.updateLore(player);
        String text = lore.getStack().get(DataComponents.LORE).stream()
                .map(PlainTextComponentSerializer.plainText()::serialize).collect(Collectors.joining("\n"));
        assertTrue(text.contains("Combat Stats by 5%"), text);
        assertTrue(text.contains("Combat Skill 20"), text);
    }

    @Test
    void blockHelmetsFitIntoTheHelmetSlot() {
        for (ItemType helmet : List.of(ItemType.LEAFLET_HELMET, ItemType.EMERALD_ARMOR_HELMET)) {
            assertNotNull(new NonPlayerItemUpdater(new SkyBlockItem(helmet)).getUpdatedItem().build()
                    .get(DataComponents.EQUIPPABLE), helmet.name());
            assertNotNull(PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(helmet).getItemStack()).build()
                    .get(DataComponents.EQUIPPABLE), helmet.name());
        }
    }

    @Test
    void arrowsOfTheSkeletonHatDoNotFailWithoutAnInstance() {
        wear(ItemType.SKELETON_HAT);
        ArmorSetEffectDispatcher.onMobHit(player, mob(EntityType.ZOMBIE, MobType.UNDEAD), 10, SetHitType.ARROW);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allNonPetStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                return ItemStatistics.add(allArmorStatistics(causer, enemy), ItemStatistic.getOfAllBaseValues());
            }
        };
        private int combatLevel;
        private DungeonRun run;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "ArmorTest"), new PlayerConnection() {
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
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return switch (category) {
                        case COMBAT -> combatLevel;
                        case ENCHANTING -> 60;
                        default -> 0;
                    };
                }
            };
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }

        @Override
        public Pos getPosition() {
            return Pos.ZERO;
        }

        @Override
        public DungeonRun getDungeonRun() {
            return run;
        }
    }
}
