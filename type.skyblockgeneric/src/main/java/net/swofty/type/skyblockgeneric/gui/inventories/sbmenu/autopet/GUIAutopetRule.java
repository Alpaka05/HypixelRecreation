package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet;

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
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.autopet.AutopetRule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.function.UnaryOperator;

@RequiredArgsConstructor
public class GUIAutopetRule extends StatelessView {
    private static final int FIRST_EXCEPTION_SLOT = 29;

    private final int index;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Autopet Rule #{}", InventoryType.CHEST_6_ROW, index + 1);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        List<AutopetRule> rules = Autopet.data(player).getRules();
        if (index >= rules.size()) return;
        AutopetRule rule = rules.get(index);

        layout.slot(12, ItemStacks.item(rule.trigger().getIcon(), 1, Text.of("<a>Autopet Rule #{}", index + 1),
                rule.describe(player)));
        layout.slot(14, ItemStacks.item(Material.BONE, """
                <a>Pet
                <7>Choose which pet this rule
                <7>equips.

                <e>Click to change!"""), (_, c) -> GUIAutopetOptions.open(c, AutopetOptions.PET, (petCtx, pet) -> {
            edit(player, current -> current.withPet(ItemType.valueOf(pet)));
            petCtx.pop();
        }));

        for (int i = 0; i < AutopetRule.MAX_EXCEPTIONS; i++) {
            int slot = i;
            if (slot < rule.exceptions().size()) {
                AutopetRule.Except except = rule.exceptions().get(slot);
                layout.slot(FIRST_EXCEPTION_SLOT + i, ItemStacks.item(except.type().getIcon(), """
                        <c>Except
                        {}

                        <e>Click to remove!""", except.type().describe(player, except.option())), (_, c) -> {
                    edit(player, current -> slot < current.exceptions().size() ? current.withoutException(slot) : current);
                    c.session(DefaultState.class).refresh();
                });
            } else {
                layout.slot(FIRST_EXCEPTION_SLOT + i, ItemStacks.item(Material.GRAY_DYE, """
                        <c>Empty Exception
                        <7>The rule is ignored while one of
                        <7>its exceptions applies.

                        <e>Click to add an exception!"""), (_, c) -> c.push(new GUIAutopetException(index)));
            }
        }

        layout.slot(50, ItemStacks.item(Material.LAVA_BUCKET, """
                <c>Delete Rule

                <e>Click to delete!"""), (_, c) -> {
            if (index < rules.size() && rules.get(index) == rule) {
                rules.remove(index);
                Autopet.save(player);
            }
            c.backOrClose();
        });
    }

    private void edit(SkyBlockPlayer player, UnaryOperator<AutopetRule> change) {
        edit(player, index, change);
    }

    static void edit(SkyBlockPlayer player, int index, UnaryOperator<AutopetRule> change) {
        List<AutopetRule> rules = Autopet.data(player).getRules();
        if (index >= rules.size()) return;
        rules.set(index, change.apply(rules.get(index)));
        Autopet.save(player);
    }
}
