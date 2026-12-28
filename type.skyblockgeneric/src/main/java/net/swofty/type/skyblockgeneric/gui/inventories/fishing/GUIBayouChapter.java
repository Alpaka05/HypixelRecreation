package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

import lombok.RequiredArgsConstructor;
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
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUIBayouChapter extends StatelessView {
    private final BayouChapter chapter;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Backwater Bayou ➜ " + chapter.getDisplayName(), InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Components.fill(layout);
        Components.close(layout, 31);
        Components.back(layout, 30, ctx);
        layout.slot(4, ItemStacks.head(GUIBayouChapters.ISLAND_TEXTURE, "<2>{}", chapter.getDisplayName()));

        int slot = 10;
        for (BayouTask task : chapter.getTasks()) {
            boolean completed = BayouChapterService.isCompleted(player, task);
            layout.slot(slot++, ItemStacks.item(completed ? Material.LIME_DYE : Material.GRAY_DYE, """
                    {}

                    <7>Reward
                    <8>+<3>{:,} Fishing XP

                    {}""",
                Text.of(completed ? "<a>{}" : "<c>{}", task.getDisplayName()),
                chapter.getFishingXpPerTask(),
                completed ? Text.of("<a><l>COMPLETE") : Text.of("<c><l>INCOMPLETE")));
        }

        layout.slot(22, ItemStacks.item(Material.ENDER_CHEST, Text.of("<a>{} Rewards", chapter.getDisplayName()), rewardLore(player)),
            (_, viewCtx) -> {
                SkyBlockPlayer viewer = (SkyBlockPlayer) viewCtx.player();
                if (BayouChapterService.claim(viewer, chapter)) {
                    viewer.playSuccessSound();
                    viewer.sendMessage("<a>You claimed your {} rewards!", chapter.getDisplayName());
                    viewCtx.session(DefaultState.class).refresh();
                }
            });
    }

    private List<Text> rewardLore(SkyBlockPlayer player) {
        List<Text> lore = new ArrayList<>();
        chapter.getItemRewards().forEach((type, amount) -> lore.add(
            Text.of("<8>+<7>{}x <color:{}>{}", amount, type.rarity.getColor(), type.getDisplayName())));
        if (chapter == BayouChapter.VII) {
            lore.add(Text.of("<8>+<6>Pearl of the Swamp"));
            lore.add(Text.of("<7>  Permanently grants <6>+1 Treasure Chance<7>."));
        }
        lore.add(Text.of("<8>+<b>{} SkyBlock XP", chapter.getSkyBlockXp()));
        lore.add(Text.empty());
        if (BayouChapterService.isClaimed(player, chapter)) {
            lore.add(Text.of("<a><l>CLAIMED"));
        } else if (BayouChapterService.canClaim(player, chapter)) {
            lore.add(Text.of("<e>Click to claim!"));
        } else {
            lore.add(Text.of("<c>Complete all tasks to claim!"));
        }
        return lore;
    }
}
