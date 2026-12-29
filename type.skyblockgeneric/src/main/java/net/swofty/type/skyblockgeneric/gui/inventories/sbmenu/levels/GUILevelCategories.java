package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCategory;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** "Ways to Level Up", or the parts a category like Skill Related Tasks is split up into. */
public class GUILevelCategories extends StatelessView {
    private static final int[] WAYS_SLOTS = {11, 12, 13, 14, 15, 21, 22, 23};
    private static final int[] PART_SLOTS = {10, 12, 14, 16};

    private final @Nullable SkyBlockLevelCategory parent;

    public GUILevelCategories(@Nullable SkyBlockLevelCategory parent) {
        this.parent = parent;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(parent == null ? "Ways to Level Up" : parent.getDisplayName() + " Tasks", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 40);
        Components.back(layout, 39, ctx);

        List<SkyBlockLevelCategory> categories = SkyBlockLevelCategory.childrenOf(parent);
        int[] slots = parent == null ? WAYS_SLOTS : PART_SLOTS;
        for (int index = 0; index < categories.size(); index++) {
            SkyBlockLevelCategory category = categories.get(index);
            layout.slot(slots[index], (s, c) -> {
                PlayerSkyBlockExperience experience = ((SkyBlockPlayer) c.player()).getSkyBlockExperience();
                return ItemStacks.item(category.getIcon(), Text.of("<a>{} Tasks", category.getDisplayName()), lore(category, experience));
            }, (click, c) -> {
                if (category.getChildren().isEmpty()) c.push(new GUILevelTasks(category));
                else c.push(new GUILevelCategories(category));
            });
        }
    }

    static List<Text> lore(SkyBlockLevelCategory category, PlayerSkyBlockExperience experience) {
        List<SkyBlockLevelTask> tasks = category.getTasks();
        List<SkyBlockLevelTask> capped = tasks.stream().filter(SkyBlockLevelTask::isCapped).toList();
        double done = capped.stream().mapToDouble(task -> Math.min(task.getXp(experience), task.getMaximumXp())).sum();
        double total = capped.stream().mapToDouble(SkyBlockLevelTask::getMaximumXp).sum();
        List<Text> names = category.getChildren().isEmpty()
                ? tasks.stream().map(task -> Text.of("<7>▶ <f>{}", task.getDisplayName())).toList()
                : category.getChildren().stream().map(child -> Text.of("<7>▶ <f>{}", child.getDisplayName())).toList();
        return LevelProgressLore.spaced(List.of(names,
                List.of(Text.of("<7>Progress to Complete Category: <6>{}%", LevelProgressLore.percent(total == 0 ? 0 : done / total)),
                        LevelProgressLore.bar(done, total, " XP")),
                List.of(Text.of("<e>Click to view tasks!"))));
    }
}
