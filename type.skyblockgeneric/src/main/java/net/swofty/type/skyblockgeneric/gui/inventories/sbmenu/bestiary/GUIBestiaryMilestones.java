package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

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
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary.PlayerBestiary;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
public class GUIBestiaryMilestones extends StatelessView {
    static final int PER_PAGE = GUIBestiaryFamilies.DISPLAY_SLOTS.length;

    private final int page;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(Text.of("({}/{}) Bestiary Milestones", page + 1, pages()),
                InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);

        PlayerBestiary bestiary = ((SkyBlockPlayer) ctx.player()).getBestiaryData();
        layout.slot(4, (_, _) -> ItemStacks.item(Material.EXPERIENCE_BOTTLE, 1,
                Text.of("<a>Bestiary Milestone {}", bestiary.getMilestone()), BestiaryLore.milestones(bestiary)));

        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < BestiaryMilestones.highest(); i++) {
            int milestone = page * PER_PAGE + i + 1;
            layout.slot(GUIBestiaryFamilies.DISPLAY_SLOTS[i], (_, _) -> {
                int reached = bestiary.getMilestone();
                boolean unlocked = milestone <= reached;
                boolean claimable = unlocked && milestone > bestiary.getClaimedMilestone()
                        && BestiaryMilestones.combatXp(milestone) > 0;
                List<Text> lore = BestiaryLore.milestoneRewards(milestone);
                lore.add(Text.empty());
                lore.add(Text.of(claimable ? "<e>Click to claim!" : unlocked ? "<a><l>UNLOCKED" : "<c>Not reached yet!"));
                Material icon = claimable ? Material.EXPERIENCE_BOTTLE
                        : unlocked ? Material.LIME_STAINED_GLASS_PANE
                        : milestone == reached + 1 ? Material.YELLOW_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
                return ItemStacks.item(icon, 1,
                        Text.of(unlocked ? "<a>Milestone {}" : milestone == reached + 1 ? "<e>Milestone {}" : "<c>Milestone {}",
                                milestone), lore);
            }, (_, c) -> {
                if (milestone > bestiary.getMilestone() || !BestiaryMilestones.hasRewardToClaim(bestiary)) return;
                BestiaryMilestones.claim((SkyBlockPlayer) c.player());
                c.session(DefaultState.class).refresh();
            });
        }

        if (page > 0) pageButton(layout, 45, "<a>Previous Page", page - 1);
        if (page + 1 < pages()) pageButton(layout, 53, "<a>Next Page", page + 1);
    }

    private static void pageButton(ViewLayout<DefaultState> layout, int slot, String name, int target) {
        layout.slot(slot, ItemStacks.item(Material.ARROW, 1, Text.of(name), List.of(Text.of("<e>Page {}", target + 1))),
                (_, c) -> c.replace(new GUIBestiaryMilestones(target)));
    }

    private static int pages() {
        return Math.max(1, Math.ceilDiv(BestiaryMilestones.highest(), PER_PAGE));
    }
}
