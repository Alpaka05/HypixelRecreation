package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.PaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.levels.LevelsGuide;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** All tasks one topic of a guide stage asks for. */
public class GUILevelsGuideTopic extends PaginatedView<LevelsGuide.Task, GUILevelsGuideTopic.TopicState> {
    private final LevelsGuide guide;
    private final LevelsGuide.Topic topic;

    public GUILevelsGuideTopic(LevelsGuide guide, LevelsGuide.Topic topic) {
        this.guide = guide;
        this.topic = topic;
    }

    public static TopicState createInitialState(LevelsGuide.Topic topic) {
        return new TopicState(topic.tasks(), 0);
    }

    @Override
    public ViewConfiguration<TopicState> configuration() {
        return new ViewConfiguration<>(guide + " ➜ " + topic.name(), InventoryType.CHEST_6_ROW);
    }

    @Override
    protected int[] getPaginatedSlots() {
        return DEFAULT_SLOTS;
    }

    @Override
    protected int getNextPageSlot() {
        return 53;
    }

    @Override
    protected int getPreviousPageSlot() {
        return 45;
    }

    @Override
    protected ItemStack.Builder renderItem(LevelsGuide.Task task, int index, HypixelPlayer player) {
        boolean complete = task.completed().test((SkyBlockPlayer) player);
        return ItemStacks.named(complete ? Material.LIME_DYE : Material.GRAY_DYE,
                Text.of(complete ? "<a>✔ {}" : "<c>✖ {}", task.name()));
    }

    @Override
    protected void onItemClick(ClickContext<TopicState> click, ViewContext ctx, LevelsGuide.Task task, int index) {
    }

    @Override
    protected boolean shouldFilterFromSearch(TopicState state, LevelsGuide.Task task) {
        return false;
    }

    @Override
    protected void layoutCustom(ViewLayout<TopicState> layout, TopicState state, ViewContext ctx) {
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);
    }

    public record TopicState(List<LevelsGuide.Task> items, int page) implements PaginatedState<LevelsGuide.Task> {
        @Override
        public TopicState withPage(int page) {
            return new TopicState(items, page);
        }

        @Override
        public TopicState withItems(List<LevelsGuide.Task> items) {
            return new TopicState(items, page);
        }
    }
}
