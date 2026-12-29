package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.levels.LevelsGuide;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUILevelsGuide extends StatelessView {
    private static final int FIRST_STAGE_SLOT = 1;
    private static final int TASKS_PER_ITEM = 12;

    private static final int[] BORDER_SLOTS = {
            9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 51, 52, 53
    };

    private static final int[] TASK_SLOTS = {
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final LevelsGuide guide;

    public GUILevelsGuide(LevelsGuide guide) {
        this.guide = guide;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return ViewConfiguration.withText((state, ctx) -> Text.key("gui_sbmenu.levels.guide.title", guide), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);

        for (int slot : BORDER_SLOTS) {
            layout.slot(slot, ItemStacks.named(guide.getGlassMaterial(), ""));
        }
        layout.slot(50, (s, c) -> ItemStacks.item(Material.REDSTONE_TORCH, 1, Text.key("gui_sbmenu.levels.guide.info"),
                Text.keyLines("gui_sbmenu.levels.guide.info.lore")));

        for (LevelsGuide stage : LevelsGuide.values()) {
            layout.slot(FIRST_STAGE_SLOT + stage.ordinal(), (s, c) -> ItemStacks.item(stage.getGlassMaterial(),
                    Text.of("<a>{}", stage), stageLore(stage, (SkyBlockPlayer) c.player())), (click, c) -> {
                if (stage != guide && stage.isUnlocked((SkyBlockPlayer) c.player())) c.replace(new GUILevelsGuide(stage));
            });
        }

        for (int index = 0; index < guide.getTopics().size(); index++) {
            LevelsGuide.Topic topic = guide.getTopics().get(index);
            layout.slot(TASK_SLOTS[index], (s, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                boolean complete = topic.countCompleted(player) == topic.tasks().size();
                return ItemStacks.item(topic.icon(), Text.of(complete ? "<a>✔ {}" : "<c>✖ <e>{}", topic.name()), topicLore(topic, player));
            }, (click, c) -> c.push(new GUILevelsGuideTopic(guide, topic), GUILevelsGuideTopic.createInitialState(topic)));
        }
    }

    private List<Text> stageLore(LevelsGuide stage, SkyBlockPlayer player) {
        int done = stage.countCompleted(player);
        int total = stage.getTaskCount();
        List<Text> lore = new ArrayList<>(List.of(Text.of("<8>{}", stage.getGamePhase()), Text.empty(),
                Text.of("<7>Total Progress: <3>{}%", LevelProgressLore.percent((double) done / total)),
                LevelProgressLore.bar(done, total, ""), Text.empty()));
        if (stage == guide) {
            lore.add(Text.of("<a><l>SELECTED"));
        } else if (stage.isUnlocked(player)) {
            lore.add(Text.of("<e>Click to select!"));
        } else {
            lore.add(Text.of("<c>Complete 50% of the previous stage"));
            lore.add(Text.of("<c>to unlock this one!"));
        }
        return lore;
    }

    static List<Text> topicLore(LevelsGuide.Topic topic, SkyBlockPlayer player) {
        List<Text> lore = new ArrayList<>(List.of(Text.of(topic.tasks().size() == 1 ? "<8>{} Task" : "<8>{} Tasks", topic.tasks().size()),
                Text.empty()));
        topic.tasks().stream().limit(TASKS_PER_ITEM).forEach(task ->
                lore.add(Text.of(task.completed().test(player) ? "<a>✔ <8>{}" : "<c>✖ <f>{}", task.name())));
        if (topic.tasks().size() > TASKS_PER_ITEM) lore.add(Text.of("<8>+{} more", topic.tasks().size() - TASKS_PER_ITEM));
        lore.add(Text.empty());
        lore.add(Text.of("<e>Click to view!"));
        return lore;
    }
}
