package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.levels.LevelsGuide;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCategory;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelMenusTest {
    /** Its text comes from the translations, which tests do not load. */
    private static final int GUIDE_INFO_SLOT = 50;

    private SkyBlockPlayer player;

    @BeforeAll
    static void load() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void join() {
        player = LevelTestServer.player();
    }

    @AfterEach
    void leave() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void everyCategoryTaskAndPageCanBeOpened() {
        String ways = render(new GUILevelCategories(null), new DefaultState());
        for (SkyBlockLevelCategory category : SkyBlockLevelCategory.childrenOf(null)) {
            assertTrue(ways.contains(category.getDisplayName() + " Tasks"), ways);
        }
        assertTrue(render(new GUILevelCategories(SkyBlockLevelCategory.SKILL_RELATED), new DefaultState()).contains("Mining Tasks"));

        for (SkyBlockLevelTask task : SkyBlockLevelTask.values()) {
            String tasks = render(new GUILevelTasks(task.getCategory()), new DefaultState());
            assertTrue(tasks.contains(task.getDisplayName()), tasks);
            GUILevelTaskSteps menu = new GUILevelTaskSteps(task);
            for (int page = 0; page * 28 < task.getGroups().size(); page++) {
                String steps = render(menu, GUILevelTaskSteps.createInitialState(task).withPage(page));
                assertTrue(steps.contains(task.getGroups().get(page * 28)), steps);
            }
        }
    }

    @Test
    void theGuideOpensStageByStage() {
        assertEquals(LevelsGuide.STARTER, LevelsGuide.currentStage(player));
        for (LevelsGuide stage : LevelsGuide.values()) {
            String guide = render(new GUILevelsGuide(stage), new DefaultState());
            assertTrue(guide.contains("SELECTED"), guide);
            for (LevelsGuide.Topic topic : stage.getTopics()) {
                assertTrue(guide.contains("✖ " + topic.name()), guide);
                assertTrue(render(new GUILevelsGuideTopic(stage, topic), GUILevelsGuideTopic.createInitialState(topic))
                        .contains(topic.tasks().getFirst().name()));
            }
        }

        for (SkillCategories skill : SkillCategories.values()) {
            if (SkyBlockLevelCause.getSkillCause(skill, 4) == null) continue;
            player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getSkillCause(skill, 4));
        }
        for (String item : new String[]{"SEEDS", "WHEAT", "COBBLESTONE", "CARROT", "NETHER_WART", "POTATO", "OAK_LOG", "FEATHER", "LEATHER",
                "CHICKEN", "COAL", "GOLD_INGOT", "GRAVEL", "IRON_INGOT", "ROTTEN_FLESH", "MELON_SLICE", "PUMPKIN"}) {
            player.getCollection().set(ItemType.valueOf(item), 1_000_000);
        }
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.COLLECTIONS);
        assertEquals(27, LevelsGuide.STARTER.countCompleted(player));
        assertFalse(LevelsGuide.AMATEUR.isUnlocked(player));

        player.getAccessoryBag().addDiscoveredAccessory(ItemType.WOLF_PAW);
        player.getAccessoryBag().addDiscoveredAccessory(ItemType.FARMING_TALISMAN);
        assertEquals(LevelsGuide.AMATEUR, LevelsGuide.currentStage(player));
    }

    private <S> String render(View<S> menu, S state) {
        ViewContext context = new ViewContext(player, null, null);
        ViewLayout<S> layout = new ViewLayout<>(menu.configuration().getInventoryType());
        menu.layout(layout, state, context);
        Map<Integer, String> items = new TreeMap<>();
        layout.components().forEach((slot, component) -> {
            if (menu instanceof GUILevelsGuide && slot == GUIDE_INFO_SLOT) return;
            assertTrue(slot < menu.configuration().getInventoryType().getSize(), "slot " + slot);
            ItemStack item = component.render().apply(state, context).build();
            if (item.isAir() || item.get(DataComponents.CUSTOM_NAME) == null) return;
            items.put(slot, ItemStacks.nameText(item).plain() + "\n" + ItemStacks.loreText(item).stream()
                    .map(line -> "    " + line.plain()).collect(Collectors.joining("\n")));
        });
        String text = String.join("\n", items.values());
        assertFalse(text.contains("{}") || text.contains("{:"), text);
        return text;
    }
}
