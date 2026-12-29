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
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelStep;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

/** Everything there is to do for one task. Tiers of the same thing share an item. */
public class GUILevelTaskSteps extends PaginatedView<String, GUILevelTaskSteps.StepsState> {
    private final SkyBlockLevelTask task;

    public GUILevelTaskSteps(SkyBlockLevelTask task) {
        this.task = task;
    }

    public static StepsState createInitialState(SkyBlockLevelTask task) {
        return new StepsState(task.getGroups(), 0);
    }

    @Override
    public ViewConfiguration<StepsState> configuration() {
        return new ViewConfiguration<>(task.getCategory().getDisplayName() + " ➜ " + task.getDisplayName(), InventoryType.CHEST_6_ROW);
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
    protected ItemStack.Builder renderItem(String group, int index, HypixelPlayer player) {
        PlayerSkyBlockExperience experience = ((SkyBlockPlayer) player).getSkyBlockExperience();
        List<SkyBlockLevelStep> steps = task.getSteps(group);
        boolean complete = steps.stream().allMatch(step -> experience.hasExperienceFor(step.cause()));
        return ItemStacks.item(complete ? Material.LIME_DYE : Material.GRAY_DYE, Text.of(complete ? "<a>{}" : "<c>{}", group),
                lore(steps, experience));
    }

    static List<Text> lore(List<SkyBlockLevelStep> steps, PlayerSkyBlockExperience experience) {
        SkyBlockLevelStep next = steps.stream().filter(step -> !experience.hasExperienceFor(step.cause())).findFirst().orElse(null);
        List<List<Text>> sections = new ArrayList<>();
        if (steps.size() > 1) {
            double total = steps.stream().mapToDouble(step -> step.cause().xpReward()).sum();
            double done = steps.stream().filter(step -> experience.hasExperienceFor(step.cause()))
                    .mapToDouble(step -> step.cause().xpReward()).sum();
            sections.add(List.of(Text.of("<7>Total Progress: <3>{}%", LevelProgressLore.percent(total == 0 ? 0 : done / total)),
                    LevelProgressLore.bar(done, total, " XP")));
        }
        if (next == null) {
            sections.add(List.of(Text.of("<a><l>COMPLETED!")));
        } else {
            sections.add(List.of(Text.of("<7>{}", next.name()), Text.of("<8>+<b>{} SkyBlock XP", Math.round(next.cause().xpReward()))));
            sections.add(List.of(steps.size() == 1 ? Text.of("<e>This task can only be completed once!")
                    : Text.of("<e>This task can be completed {} times!", steps.size())));
        }
        return LevelProgressLore.spaced(sections);
    }

    @Override
    protected void onItemClick(ClickContext<StepsState> click, ViewContext ctx, String group, int index) {
    }

    @Override
    protected boolean shouldFilterFromSearch(StepsState state, String group) {
        return false;
    }

    @Override
    protected void layoutCustom(ViewLayout<StepsState> layout, StepsState state, ViewContext ctx) {
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);
        layout.slot(4, (s, c) -> ItemStacks.item(task.getIcon(), Text.of("<a>{}", task.getDisplayName()),
                LevelProgressLore.spaced(List.of(LevelProgressLore.wrap(task.getDescription()),
                        LevelProgressLore.totalProgress(task, ((SkyBlockPlayer) c.player()).getSkyBlockExperience())))));
    }

    public record StepsState(List<String> items, int page) implements PaginatedState<String> {
        @Override
        public StepsState withPage(int page) {
            return new StepsState(items, page);
        }

        @Override
        public StepsState withItems(List<String> items) {
            return new StepsState(items, page);
        }
    }
}
