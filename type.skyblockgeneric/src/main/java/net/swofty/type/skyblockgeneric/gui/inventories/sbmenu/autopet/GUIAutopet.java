package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet;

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
import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetRule;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAutopet;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIAutopet extends StatelessView {
    private static final int[] RULE_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Autopet Rules", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        DatapointAutopet.AutopetData data = Autopet.data(player);
        for (int i = 0; i < Autopet.MAX_RULES; i++) {
            int index = i;
            if (index < data.getRules().size()) {
                AutopetRule rule = data.getRules().get(index);
                List<Text> lore = new ArrayList<>(rule.describe(player));
                lore.add(Text.empty());
                lore.add(Text.of("<e>Click to edit!"));
                layout.slot(RULE_SLOTS[i], ItemStacks.item(rule.trigger().getIcon(), 1,
                        Text.of("<a>Autopet Rule #{}", index + 1), lore), (_, c) -> c.push(new GUIAutopetRule(index)));
            } else if (index < data.getUnlockedRules()) {
                layout.slot(RULE_SLOTS[i], ItemStacks.item(Material.GREEN_STAINED_GLASS_PANE, """
                        <a>Empty Rule
                        <7>Equip a pet automatically
                        <7>whenever something happens.

                        <e>Click to create a rule!"""), (_, c) -> c.push(new GUIAutopetTrigger()));
            } else {
                layout.slot(RULE_SLOTS[i], ItemStacks.item(Material.RED_STAINED_GLASS_PANE, """
                        <c>Locked Rule
                        <7>Unlock more rules with the
                        <c>Autopet Rules 2-Pack <7>from
                        <d>Elizabeth<7>."""));
            }
        }
    }
}
