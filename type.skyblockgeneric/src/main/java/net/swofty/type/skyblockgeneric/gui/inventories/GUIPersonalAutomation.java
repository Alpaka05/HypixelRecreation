package net.swofty.type.skyblockgeneric.gui.inventories;

import java.util.List;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryToggle;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.PersonalAutomation;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** The configuration menu of the Personal Compactor or Deletor in the player's hand. */
public class GUIPersonalAutomation implements View<GUIPersonalAutomation.State> {
    private static final int[] FILTER_SLOTS = ShopView.DEFAULT;

    public record State(ItemType accessory, @Nullable Integer bagSlot) {
    }

    public static void open(SkyBlockPlayer player, SkyBlockItem accessory) {
        open(player, accessory, null);
    }

    public static void open(SkyBlockPlayer player, SkyBlockItem accessory, @Nullable Integer bagSlot) {
        player.openView(new GUIPersonalAutomation(), new State(accessory.getAttributeHandler().getPotentialType(), bagSlot));
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.literal(state.accessory().getDisplayName()),
                InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        boolean compactor = PersonalAutomation.isCompactor(state.accessory());

        for (int index = 0; index < PersonalAutomation.slots(state.accessory()); index++) {
            int entry = index;
            layout.slot(FILTER_SLOTS[index], (s, c) -> {
                List<ItemType> filter = PersonalAutomation.filter(held(c));
                if (entry >= filter.size()) {
                    return ItemStacks.item(Material.LIGHT_GRAY_STAINED_GLASS_PANE, 1,
                            (compactor ? "<e>Empty Compactor Slot" : "<e>Empty Deletor Slot")
                                    + "\n<7>Click an item in your inventory to\n<7>add it!");
                }
                return ItemStacks.appendLore(new NonPlayerItemUpdater(new SkyBlockItem(filter.get(entry))).getUpdatedItem(),
                        List.of(Text.empty(), Text.of("<e>Click to remove!")));
            }, (click, c) -> {
                SkyBlockItem accessory = held(c);
                List<ItemType> filter = PersonalAutomation.filter(accessory);
                if (entry >= filter.size()) return;
                filter.remove(entry);
                PersonalAutomation.setFilter(accessory, filter);
                save(c, accessory, click.state());
            });
        }

        layout.slot(50, (s, c) -> {
            boolean enabled = AccessoryToggle.isEnabled(held(c));
            return ItemStacks.item(enabled ? Material.LIME_DYE : Material.GRAY_DYE, 1,
                    (compactor ? "<a>Auto-Compacting" : "<a>Auto-Deleting")
                            + "\n<7>Currently: " + (enabled ? "<a>ON" : "<c>OFF") + "\n\n<e>Click to toggle!");
        }, (click, c) -> {
            SkyBlockItem accessory = held(c);
            if (accessory.getAttributeHandler().getPotentialType() != click.state().accessory()) return;
            AccessoryToggle.toggle((SkyBlockPlayer) c.player(), accessory, click.state().bagSlot());
            refresh(c);
        });
    }

    @Override
    public boolean onBottomClick(ClickContext<State> click, ViewContext ctx) {
        SkyBlockItem clicked = new SkyBlockItem(ctx.player().getInventory().getItemStack(click.slot()));
        SkyBlockItem accessory = held(ctx);
        ItemType type = click.state().accessory();
        if (clicked.isAir() || accessory.getAttributeHandler().getPotentialType() != type) return false;

        List<ItemType> filter = PersonalAutomation.filter(accessory);
        ItemType added = clicked.getAttributeHandler().getPotentialType();
        if (!PersonalAutomation.canFilter(type, clicked)) {
            ctx.player().sendMessage("<c>You can't add this item!");
        } else if (!filter.contains(added) && filter.size() < PersonalAutomation.slots(type)) {
            filter.add(added);
            PersonalAutomation.setFilter(accessory, filter);
            save(ctx, accessory, click.state());
        }
        return false;
    }

    private static SkyBlockItem held(ViewContext ctx) {
        return AccessoryBagService.configurable((SkyBlockPlayer) ctx.player(), ctx.session(State.class).state().bagSlot());
    }

    private static void save(ViewContext ctx, SkyBlockItem accessory, State state) {
        if (held(ctx).getAttributeHandler().getPotentialType() != state.accessory()) return;
        AccessoryBagService.saveConfigurable((SkyBlockPlayer) ctx.player(), state.bagSlot(), accessory);
        refresh(ctx);
    }

    private static void refresh(ViewContext ctx) {
        ctx.session(State.class).refresh();
    }
}
