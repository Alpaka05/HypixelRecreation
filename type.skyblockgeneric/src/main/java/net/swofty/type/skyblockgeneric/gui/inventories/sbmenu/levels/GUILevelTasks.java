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

import java.util.ArrayList;
import java.util.List;

public class GUILevelTasks extends StatelessView {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25
    };

    private final SkyBlockLevelCategory category;

    public GUILevelTasks(SkyBlockLevelCategory category) {
        this.category = category;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Tasks ➜ " + category.getDisplayName(), InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 40);
        Components.back(layout, 39, ctx);

        List<SkyBlockLevelTask> tasks = category.getTasks();
        for (int index = 0; index < tasks.size(); index++) {
            SkyBlockLevelTask task = tasks.get(index);
            layout.slot(SLOTS[index], (s, c) -> ItemStacks.item(task.getIcon(), Text.of("<a>{}", task.getDisplayName()),
                    lore(task, ((SkyBlockPlayer) c.player()).getSkyBlockExperience())), (click, c) -> {
                if (!task.getSteps().isEmpty()) c.push(new GUILevelTaskSteps(task), GUILevelTaskSteps.createInitialState(task));
            });
        }
    }

    static List<Text> lore(SkyBlockLevelTask task, PlayerSkyBlockExperience experience) {
        List<List<Text>> sections = new ArrayList<>(List.of(
                List.of(Text.of("<8>XP Task")),
                LevelProgressLore.wrap(task.getDescription()),
                LevelProgressLore.totalProgress(task, experience),
                LevelProgressLore.shareOfTotal(task, experience)));
        if (!task.getSteps().isEmpty()) sections.add(List.of(Text.of("<e>Click to view!")));
        return LevelProgressLore.spaced(sections);
    }
}
