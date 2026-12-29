package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointToggles.Toggles.ToggleType;
import net.swofty.type.generic.gui.HypixelSignGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryCategory;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary.PlayerBestiary;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The categories of the Bestiary, or those inside of one like Fishing. */
@NoArgsConstructor
@AllArgsConstructor
public class GUIBestiary extends StatelessView {
    private static final int[] DISPLAY_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private @Nullable BestiaryCategory parent;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(parent == null ? Text.of("Bestiary")
                : Text.of("Bestiary ➜ {}", Text.of(parent.name()).plain()), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);

        PlayerBestiary bestiary = ((SkyBlockPlayer) ctx.player()).getBestiaryData();
        List<BestiaryCategory> categories = parent == null ? BestiaryRegistry.categories() : parent.subcategories();
        layout.slot(4, (_, _) -> parent == null
                ? ItemStacks.item(Material.WRITTEN_BOOK, 1, Text.of("<3>Bestiary"), BestiaryLore.overview(bestiary))
                : ItemStacks.of(parent.icon(), Text.of(parent.name()), categoryLore(bestiary, parent)));

        for (int i = 0; i < DISPLAY_SLOTS.length && i < categories.size(); i++) {
            BestiaryCategory category = categories.get(i);
            layout.slot(DISPLAY_SLOTS[i], (_, _) -> {
                List<Text> lore = categoryLore(bestiary, category);
                lore.add(Text.empty());
                lore.add(Text.of("<e>Click to view!"));
                return ItemStacks.of(category.icon(), Text.of(category.name()), lore);
            }, (_, c) -> {
                if (category.subcategories().isEmpty()) {
                    c.push(GUIBestiaryFamilies.of(parent, category));
                } else {
                    c.push(new GUIBestiary(category));
                }
            });
        }

        layout.slot(50, ItemStacks.item(Material.OAK_SIGN, """
                <a>Search Bestiary
                <7>Search through all of the mobs in
                <7>the Bestiary.

                <e>Click to search!"""), (_, c) -> new HypixelSignGUI(c.player())
                .open(new String[]{"Enter query", ""}).thenAccept(query -> {
                    if (query != null && !query.isBlank()) c.player().openView(GUIBestiaryFamilies.search(query));
                }));
        overallProgress(layout);
        layout.slot(53, (_, _) -> {
            List<Text> lore = BestiaryLore.milestones(bestiary);
            lore.add(Text.empty());
            lore.add(Text.of("<e>Click to view milestones!"));
            return ItemStacks.item(Material.EXPERIENCE_BOTTLE, 1,
                    Text.of("<a>Bestiary Milestone {}", bestiary.getMilestone()), lore);
        }, (_, c) -> c.push(new GUIBestiaryMilestones(bestiary.getMilestone() / GUIBestiaryMilestones.PER_PAGE)));
    }

    static List<Text> categoryLore(PlayerBestiary bestiary, BestiaryCategory category) {
        List<Text> lore = new ArrayList<>(category.lore().stream().map(Text::parse).toList());
        if (!lore.isEmpty()) lore.add(Text.empty());
        lore.addAll(BestiaryLore.families(bestiary, category.allFamilies()));
        return lore;
    }

    static void overallProgress(ViewLayout<DefaultState> layout) {
        layout.slot(52, (_, c) -> ItemStacks.item(Material.ENDER_EYE, """
                        <a>Overall Progress
                        <7>Toggles whether Families show how
                        <7>close they are to being completed.

                        <7>Overall Progress: {}

                        <e>Click to toggle!""",
                Text.of(((SkyBlockPlayer) c.player()).getToggles().get(ToggleType.BESTIARY_OVERALL_PROGRESS)
                        ? "<a>SHOWN" : "<c>HIDDEN")), (_, c) -> {
            ((SkyBlockPlayer) c.player()).getToggles().inverse(ToggleType.BESTIARY_OVERALL_PROGRESS);
            c.session(DefaultState.class).refresh();
        });
    }
}
