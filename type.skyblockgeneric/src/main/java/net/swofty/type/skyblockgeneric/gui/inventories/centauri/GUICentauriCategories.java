package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.inventories.GUICreative;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class GUICentauriCategories implements View<GUICentauriCategories.State> {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withString((state, ctx) -> "Choose a Category", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        CentauriItemFilter filter = state.list().filter();
        List<CentauriItem> items = filter.withCategory(null).apply(CentauriItemCatalog.items((SkyBlockPlayer) ctx.player()));

        category(layout, SLOTS[0], filter, null, items.size());
        int index = 1;
        for (CentauriItemCategory category : CentauriItemCategory.values()) {
            category(layout, SLOTS[index++], filter, category,
                    items.stream().filter(item -> item.categories().contains(category)).count());
        }

        layout.slot(48, ItemStacks.lore(Components.BACK_BUTTON, "<7>To the item list"),
                (_, c) -> c.replace(new GUICreative(), state.list()));
        Components.close(layout, 49);
    }

    private static void category(ViewLayout<State> layout, int slot, CentauriItemFilter filter,
                                 @Nullable CentauriItemCategory category, long amount) {
        Material icon = category == null ? Material.CHEST : category.getIcon();
        var item = ItemStacks.item(icon, """
                <a>{}
                <7>Items: <e>{}

                <e>Click to view!""", category == null ? "All Items" : category.getDisplayName(), amount);
        layout.slot(slot, filter.category() == category ? ItemStacks.enchanted(item) : item, (_, c) ->
                c.replace(new GUICreative(), GUICreative.createState((SkyBlockPlayer) c.player(), filter.withCategory(category))));
    }

    public record State(GUICreative.CreativeState list) {
    }
}
