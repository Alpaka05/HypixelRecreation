package net.swofty.type.skyblockgeneric.item.handlers.necromancy;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeSouls.Soul;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** The souls in the held weapon. */
final class GUISouls extends StatelessView {
    private static final int FIRST_SLOT = 9;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return ViewConfiguration.withString((_, _) -> "Raise Souls", InventoryType.CHEST_3_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 22);
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        List<Soul> souls = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getSouls();
        for (int index = 0; index < Math.min(souls.size(), FIRST_SLOT); index++) {
            Soul soul = souls.get(index);
            layout.slot(FIRST_SLOT + index, ItemStacks.item(Necromancy.skullOf(soul), """
                    <8>[<7>Lv{}<8>] <a>{}
                    <7>Health: <c>{}❤
                    <7>Damage: <c>{}
                    <7>Mana Cost: <3>{}

                    <e>Click to remove!""", soul.level(), soul.name(), StringUtility.commaify(Math.round(soul.health())),
                    StringUtility.commaify(Math.round(soul.damage())), Necromancy.manaCost(List.of(soul))), (_, view) -> {
                Necromancy.raisedBy(player).stream().filter(raised -> raised.getSoul().equals(soul)).findFirst()
                        .ifPresent(RaisedSoul::remove);
                Necromancy.removeSoul(player, soul);
                view.replace(new GUISouls());
            });
        }
    }
}
