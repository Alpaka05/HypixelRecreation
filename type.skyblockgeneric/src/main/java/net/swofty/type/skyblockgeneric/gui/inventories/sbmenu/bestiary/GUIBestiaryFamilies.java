package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryCategory;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary.PlayerBestiary;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/** The families of a category or those a search found. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class GUIBestiaryFamilies extends StatelessView {
    static final int[] DISPLAY_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final String title;
    private final Function<PlayerBestiary, ItemStack.Builder> header;
    private final List<BestiaryFamily> families;
    private final int page;

    static GUIBestiaryFamilies of(@Nullable BestiaryCategory parent, BestiaryCategory category) {
        String parentName = parent == null ? "Bestiary" : Text.of(parent.name()).plain();
        return new GUIBestiaryFamilies(parentName + " ➜ " + Text.of(category.name()).plain(),
                bestiary -> ItemStacks.of(category.icon(), Text.of(category.name()),
                        GUIBestiary.categoryLore(bestiary, category)),
                category.families(), 0);
    }

    public static GUIBestiaryFamilies search(String query) {
        List<BestiaryFamily> found = BestiaryRegistry.search(query);
        return new GUIBestiaryFamilies("Search Results", _ -> ItemStacks.item(Material.OAK_SIGN, """
                <a>Search Results
                <7>Query: <e>{}
                <7>Results: <a>{}""", query, found.size()), found, 0);
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(pages() == 1 ? Text.of("{}", title)
                : Text.of("({}/{}) {}", page + 1, pages(), title), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        if (!Components.back(layout, 48, ctx)) {
            layout.slot(48, ItemStacks.lore(Components.BACK_BUTTON, "<7>To Bestiary"),
                    (_, c) -> c.replace(new GUIBestiary()));
        }
        GUIBestiary.overallProgress(layout);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        layout.slot(4, (_, _) -> header.apply(player.getBestiaryData()));

        int start = page * DISPLAY_SLOTS.length;
        for (int i = 0; i < DISPLAY_SLOTS.length && start + i < families.size(); i++) {
            BestiaryFamily family = families.get(start + i);
            if (player.getBestiaryData().getKills(family) == 0) {
                layout.slot(DISPLAY_SLOTS[i], ItemStacks.item(Material.GRAY_DYE, 1, """
                        <c>{}
                        <7>Kill a mob belonging to this Family to
                        <7>unlock it in your Bestiary!""", family.name()));
                continue;
            }
            layout.slot(DISPLAY_SLOTS[i], (_, _) -> {
                List<Text> lore = BestiaryLore.family(player, family);
                lore.add(Text.empty());
                lore.add(Text.of("<e>Click to view!"));
                return ItemStacks.of(family.icon(), family.displayName(player.getBestiaryData().getTier(family)), lore);
            }, (_, c) -> c.push(new GUIBestiaryMob(family)));
        }

        if (page > 0) pageButton(layout, 45, "<a>Previous Page", page - 1);
        if (page + 1 < pages()) pageButton(layout, 53, "<a>Next Page", page + 1);
    }

    private void pageButton(ViewLayout<DefaultState> layout, int slot, String name, int target) {
        layout.slot(slot, ItemStacks.item(Material.ARROW, 1, Text.of(name), List.of(Text.of("<e>Page {}", target + 1))),
                (_, c) -> c.replace(new GUIBestiaryFamilies(title, header, families, target)));
    }

    private int pages() {
        return Math.max(1, Math.ceilDiv(families.size(), DISPLAY_SLOTS.length));
    }
}
