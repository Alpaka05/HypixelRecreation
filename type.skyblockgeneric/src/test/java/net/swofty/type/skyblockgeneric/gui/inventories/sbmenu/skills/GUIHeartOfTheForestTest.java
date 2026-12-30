package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.skills;

import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.GUITreeSlots;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeType;
import net.swofty.type.skyblockgeneric.skilltree.TreeNodeDefinition;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class GUIHeartOfTheForestTest {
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
    void aNewPlayerStartsWithSweep() {
        Map<Integer, String> menu = render(new GUIHeartOfTheForest(true), new GUIHeartOfTheForest.State(-1));
        assertTrue(menu.get(40).startsWith("Sweep"), menu.toString());
        assertTrue(menu.get(40).contains("Click to unlock!"), menu.toString());
        assertTrue(menu.get(31).contains("Requires Tier 2"), menu.toString());
        assertTrue(menu.get(49).contains("Tokens of the Forest: 1"), menu.toString());
    }

    @Test
    void everyPerkIsShownAndCanBeMaxed() {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTF_EXPERIENCE, DatapointLong.class).setValue(547_000L);
        for (TreeNodeDefinition node : HotfService.definition().nodes()) {
            HotfService.activeTree(player).setLevel(node.id(), node.maxLevel());
        }
        String pages = render(new GUIHeartOfTheForest(true), new GUIHeartOfTheForest.State(0)).toString()
                + render(new GUIHeartOfTheForest(true), new GUIHeartOfTheForest.State(3));
        for (TreeNodeDefinition node : HotfService.definition().nodes()) assertTrue(pages.contains(node.name()), node.name());
        assertTrue(pages.contains("Tier 1") && pages.contains("Tier 8"));
    }

    @Test
    void theSlotMenuDrawsTheSavedTrees() {
        HotfService.activeTree(player).setLevel("sweep", 50);
        ViewLayout<DefaultState> layout = layout(new GUITreeSlots(SkillTreeType.HOTF), new DefaultState());
        ItemStack slot = layout.components().get(11).render().apply(new DefaultState(), new ViewContext(player, null, null)).build();
        assertEquals("      █", ItemStacks.loreText(slot).get(8).plain().stripTrailing());
    }

    private Map<Integer, String> render(View<GUIHeartOfTheForest.State> menu, GUIHeartOfTheForest.State state) {
        Map<Integer, String> items = new TreeMap<>();
        layout(menu, state).components().forEach((slot, component) -> {
            ItemStack item = component.render().apply(state, new ViewContext(player, null, null)).build();
            if (item.isAir() || item.get(DataComponents.CUSTOM_NAME) == null) return;
            items.put(slot, ItemStacks.nameText(item).plain() + "\n" + ItemStacks.loreText(item).stream()
                    .map(Text::plain).collect(Collectors.joining("\n")));
        });
        return items;
    }

    private <S> ViewLayout<S> layout(View<S> menu, S state) {
        ViewLayout<S> layout = new ViewLayout<>(menu.configuration().getInventoryType());
        menu.layout(layout, state, new ViewContext(player, null, null));
        return layout;
    }
}
