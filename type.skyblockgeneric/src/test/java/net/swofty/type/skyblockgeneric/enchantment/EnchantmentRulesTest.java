package net.swofty.type.skyblockgeneric.enchantment;

import net.minestom.server.MinecraftServer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.ItemLore;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineHandler;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreRegistry;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnchantmentRulesTest {
    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        ItemConfigParser.parseItem(Map.of("id", ItemType.ASPECT_OF_THE_END.name(), "material", "DIAMOND_SWORD",
                "rarity", "RARE", "components", List.of(Map.of("id", "STANDARD_ITEM", "standard_item_type", "SWORD")))).register();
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
    }

    @Test
    void everyLevelHasADescriptionACostAndSources() {
        for (EnchantmentType type : EnchantmentType.values()) {
            var levels = type.getEnch().getLevelsToApply(player);
            for (int level : levels.levelsFromTableToApply().keySet()) {
                assertFalse(type.getDescription(level, player).isBlank(), type + " " + level);
                type.getEnch().getStatistics(level);
                assertTrue(type.getApplyCost(level, player) >= 0, type + " " + level);
            }
            type.getEnch().getSources(player);
        }
    }

    @Test
    void booksCombineUpToTheHighestTableLevel() {
        for (EnchantmentType type : EnchantmentType.values()) {
            if (!(type.getEnch() instanceof EnchFromTable table)) continue;
            assertEquals(table.getLevelsFromTableToApply(player).maximumLevel(), type.getEnch().getMaximumCombinedLevel(), type.name());
        }
    }

    @Test
    void conflictsWorkInBothDirections() {
        for (EnchantmentType type : EnchantmentType.values()) {
            if (!(type.getEnch() instanceof ConflictingEnch conflicting)) continue;
            for (EnchantmentType other : conflicting.getConflictingEnchantments()) {
                assertTrue(((ConflictingEnch) other.getEnch()).getConflictingEnchantments().contains(type), type + " and " + other);
            }
        }
    }

    @Test
    void equalBooksCombineForFreeButNotAboveTheTable() {
        SkyBlockItem target = book(EnchantmentType.SHARPNESS, 4);
        assertTrue(canCombine(target, book(EnchantmentType.SHARPNESS, 4)));
        assertEquals(0, handler().costFunction().getCost(target, book(EnchantmentType.SHARPNESS, 4), player));
        handler().combineFunction().apply(target, book(EnchantmentType.SHARPNESS, 4));

        assertEquals(5, level(target, EnchantmentType.SHARPNESS));
        assertFalse(canCombine(target, book(EnchantmentType.SHARPNESS, 5)));
        assertFalse(canCombine(book(EnchantmentType.SHARPNESS, 6), book(EnchantmentType.SHARPNESS, 6)));
        assertFalse(canCombine(book(EnchantmentType.CHAMPION, 1), book(EnchantmentType.CHAMPION, 1)));
    }

    @Test
    void aBookNeverLowersTheLevelAndCostsItsLevels() {
        SkyBlockItem sword = sword();
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SHARPNESS, 6));

        assertFalse(canCombine(sword, book(EnchantmentType.SHARPNESS, 5)));
        assertTrue(canCombine(sword, book(EnchantmentType.SHARPNESS, 7)));
        assertEquals(200, handler().costFunction().getCost(sword, book(EnchantmentType.SHARPNESS, 7), player));
    }

    @Test
    void applyingABookReplacesConflictingEnchantments() {
        player.enchantingLevel = 60;
        SkyBlockItem sword = sword();
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.EXECUTE, 5));

        assertTrue(canCombine(sword, book(EnchantmentType.PROSECUTE, 6)));
        handler().combineFunction().apply(sword, book(EnchantmentType.PROSECUTE, 6));

        assertNull(sword.getAttributeHandler().getEnchantment(EnchantmentType.EXECUTE));
        assertEquals(6, level(sword, EnchantmentType.PROSECUTE));
    }

    @Test
    void enchantmentsNeedTheirEnchantingLevel() {
        SkyBlockItem sword = sword();
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.CRITICAL, 5));
        player.setItemInMainHand(sword.getItemStack());

        double without = player.getStatistics().mainHandStatistics(null, null).getOverall(ItemStatistic.CRITICAL_DAMAGE);
        assertFalse(canCombine(sword(), book(EnchantmentType.CRITICAL, 5)));

        player.enchantingLevel = 60;
        double with = player.getStatistics().mainHandStatistics(null, null).getOverall(ItemStatistic.CRITICAL_DAMAGE);
        assertEquals(50, with - without, 0.001);
        assertTrue(canCombine(sword(), book(EnchantmentType.CRITICAL, 5)));
    }

    @Test
    void championLevelsUpWithItsStoredCombatExperience() {
        SkyBlockItem sword = sword();
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.CHAMPION, 1));
        sword.getAttributeHandler().addStackingProgress(EnchantmentType.CHAMPION, 49_999);
        assertEquals(1, level(sword, EnchantmentType.CHAMPION));

        SkyBlockItem reloaded = new SkyBlockItem(sword.getItemStack());
        reloaded.getAttributeHandler().addStackingProgress(EnchantmentType.CHAMPION, 200_001);

        assertEquals(4, level(reloaded, EnchantmentType.CHAMPION));
        assertEquals(250_000, reloaded.getAttributeHandler().getStackingProgress(EnchantmentType.CHAMPION));
    }

    @Test
    void itemsWithoutAStackingEnchantmentDoNotCount() {
        SkyBlockItem sword = sword();
        sword.getAttributeHandler().addStackingProgress(EnchantmentType.CHAMPION, 100_000);

        assertEquals(0, sword.getAttributeHandler().getStackingProgress(EnchantmentType.CHAMPION));
    }

    @Test
    void enchantmentsAreListedAlphabetically() {
        SkyBlockItem sword = sword();
        for (EnchantmentType type : List.of(EnchantmentType.SMITE, EnchantmentType.CHAMPION, EnchantmentType.SHARPNESS,
                EnchantmentType.BANE_OF_ARTHROPODS)) {
            sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, 1));
        }

        String lore = String.join(" ", ItemLore.enchantmentLines(sword, player).stream().map(line -> line.plain()).toList());
        assertEquals("Bane of Arthropods I, Champion I Sharpness I, Smite I", lore);
    }

    @Test
    void booksTellTheirRarityRequirementsAndConflicts() {
        SkyBlockItem prosecute = book(EnchantmentType.PROSECUTE, 6);
        assertEquals(Rarity.RARE, prosecute.getAttributeHandler().getRarity());
        assertEquals(Rarity.COMMON, book(EnchantmentType.PROSECUTE, 1).getAttributeHandler().getRarity());

        List<String> lore = LoreRegistry.getHandler("ENCHANTED_BOOK").loreGenerator().apply(prosecute, player);
        assertTrue(lore.contains(" <7>- <b>Enchanting Level 25"), lore.toString());
        assertTrue(lore.contains(" <7>- <c>Execute"), lore.toString());
    }

    @Test
    @SuppressWarnings("unchecked")
    void tabascoBooksAreCraftable() throws Exception {
        for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(
                Path.of("..", "configuration", "skyblock", "items", "enchantment.yml").toFile()).get("items")) {
            if (!item.get("id").equals("ENCHANTED_BOOK")) continue;
            assertTrue(ItemConfigParser.parseItem(item).getComponent(CraftableComponent.class).getRecipes().stream()
                    .map(recipe -> recipe.getResult().getAttributeHandler().getEnchantment(EnchantmentType.TABASCO))
                    .anyMatch(tabasco -> tabasco != null && tabasco.level() == 2));
        }
    }

    private boolean canCombine(SkyBlockItem target, SkyBlockItem book) {
        return handler().validateFunction().canApply(player, target, book);
    }

    private static AnvilCombineHandler handler() {
        return AnvilCombineRegistry.getHandler("ENCHANTED_BOOK");
    }

    private static int level(SkyBlockItem item, EnchantmentType type) {
        return item.getAttributeHandler().getEnchantment(type).level();
    }

    private static SkyBlockItem sword() {
        return new SkyBlockItem(ItemType.ASPECT_OF_THE_END);
    }

    private static SkyBlockItem book(EnchantmentType type, int level) {
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, level));
        return book;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private int enchantingLevel;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "EnchantRules"), new PlayerConnection() {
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
                public Integer getCurrentLevel(SkillCategories category) {
                    return category == SkillCategories.ENCHANTING ? enchantingLevel : 0;
                }
            };
        }
    }
}
