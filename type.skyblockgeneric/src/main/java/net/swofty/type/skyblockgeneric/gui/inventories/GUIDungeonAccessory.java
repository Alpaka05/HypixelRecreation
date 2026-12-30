package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.DungeonAccessories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Selects the potion of the Infinipot or the rarity of the Catacombs Gobbler in the player's hand. */
public class GUIDungeonAccessory implements View<GUIDungeonAccessory.State> {
    private static final int FIRST_SLOT = 10;

    public record State(ItemType accessory, @Nullable Integer bagSlot) {
    }

    public static void open(SkyBlockPlayer player, SkyBlockItem accessory) {
        open(player, accessory, null);
    }

    public static void open(SkyBlockPlayer player, SkyBlockItem accessory, @Nullable Integer bagSlot) {
        player.openView(new GUIDungeonAccessory(), new State(accessory.getAttributeHandler().getPotentialType(), bagSlot));
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.literal(state.accessory().getDisplayName()),
                InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);
        List<DungeonAccessories.Choice> choices = DungeonAccessories.choices(state.accessory());
        for (int index = 0; index < choices.size(); index++) {
            DungeonAccessories.Choice choice = choices.get(index);
            layout.slot(slot(index), (_, c) -> ItemStacks.item(choice.icon(), 1, choice.displayName() + "\n\n"
                    + (isChosen(c, choice) ? "<a>Selected!" : "<e>Click to select!")), (click, c) -> {
                SkyBlockItem accessory = held(c);
                if (accessory.getAttributeHandler().getPotentialType() != click.state().accessory()) return;
                DungeonAccessories.choose(accessory, choice);
                AccessoryBagService.saveConfigurable((SkyBlockPlayer) c.player(), click.state().bagSlot(), accessory);
                c.session(State.class).refresh();
            });
        }
    }

    private static int slot(int index) {
        return index < 7 ? FIRST_SLOT + index : FIRST_SLOT + 2 + index;
    }

    private static boolean isChosen(ViewContext ctx, DungeonAccessories.Choice choice) {
        SkyBlockItem accessory = held(ctx);
        ItemType type = accessory.getAttributeHandler().getPotentialType();
        return (type == ItemType.INFINIPOT || type == ItemType.CATACOMBS_GOBBLER)
                && DungeonAccessories.chosen(accessory).equals(choice);
    }

    private static SkyBlockItem held(ViewContext ctx) {
        return AccessoryBagService.configurable((SkyBlockPlayer) ctx.player(), ctx.session(State.class).state().bagSlot());
    }
}
