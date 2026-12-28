package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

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
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapter;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIBayouChapters extends StatelessView {
    static final String ISLAND_TEXTURE = "1c0cd33590f64d346d98cdd01606938742e715dda6737353306a44f81c8ba426";

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Backwater Bayou", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Components.fill(layout);
        Components.close(layout, 31);
        layout.slot(4, ItemStacks.head(ISLAND_TEXTURE, """
                <2>Backwater Bayou
                <7>A small, marshy outlet in the middle
                <7>of nowhere. Due to its isolated
                <7>nature, people frequently come here
                <7>to dump their trash."""));

        for (BayouChapter chapter : BayouChapter.values()) {
            boolean unlocked = BayouChapterService.isUnlocked(player, chapter);
            boolean claimed = BayouChapterService.isClaimed(player, chapter);
            long completed = chapter.getTasks().stream().filter(task -> BayouChapterService.isCompleted(player, task)).count();
            Material material = claimed ? Material.LIME_STAINED_GLASS_PANE
                : unlocked ? Material.YELLOW_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;

            layout.slot(10 + chapter.ordinal(), ItemStacks.item(material, chapter.ordinal() + 1, """
                    {}
                    <7>Tasks: <a>{}<7>/<a>{}

                    {}""",
                Text.of(claimed ? "<a>{}" : unlocked ? "<e>{}" : "<c>{}", chapter.getDisplayName()),
                completed, chapter.getTasks().size(),
                unlocked ? Text.of("<e>Click to view!") : Text.of("<c>Complete the previous chapter first!")),
                (_, viewCtx) -> {
                    if (unlocked) viewCtx.push(new GUIBayouChapter(chapter));
                });
        }
    }
}
