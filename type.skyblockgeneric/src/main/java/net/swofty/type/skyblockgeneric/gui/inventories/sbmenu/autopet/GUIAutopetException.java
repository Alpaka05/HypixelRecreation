package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.autopet.AutopetException;
import net.swofty.type.skyblockgeneric.autopet.AutopetRule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor
public class GUIAutopetException extends StatelessView {
    private static final int FIRST_SLOT = 10;

    private final int rule;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Choose Rule Exception", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 30, ctx);
        Components.close(layout, 31);

        for (AutopetException type : AutopetException.values()) {
            layout.slot(FIRST_SLOT + type.ordinal(), ItemStacks.item(type.getIcon(), """
                    <c>Except
                    {}

                    <e>Click to select!""", type.describe((SkyBlockPlayer) ctx.player(), null)), (_, c) -> {
                if (type.getOptions() == null) {
                    add(c, type, null, 1);
                } else {
                    GUIAutopetOptions.open(c, type.getOptions(), (optionCtx, option) -> add(optionCtx, type, option, 2));
                }
            });
        }
    }

    private void add(ViewContext ctx, AutopetException type, @Nullable String option, int menusToRule) {
        GUIAutopetRule.edit((SkyBlockPlayer) ctx.player(), rule,
                current -> current.withException(new AutopetRule.Except(type, option)));
        ctx.navigator().popTo(menusToRule);
    }
}
