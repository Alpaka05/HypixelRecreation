package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet;

import net.minestom.server.inventory.InventoryType;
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
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAutopet;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The first step of a new rule: trigger, what it is narrowed down to, then the pet. */
public class GUIAutopetTrigger extends StatelessView {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Choose Rule Trigger", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        AutopetTrigger[] triggers = AutopetTrigger.values();
        for (int i = 0; i < triggers.length; i++) {
            AutopetTrigger trigger = triggers[i];
            layout.slot(SLOTS[i], ItemStacks.item(trigger.getIcon(), """
                    <a>Creating New Rule...
                    <c>Autopet <7>When:
                    {}

                    <e>Click to select!""", trigger.describe(player, null)), (_, c) -> {
                if (trigger.getOptions() == null) {
                    choosePet(c, trigger, null, 2);
                } else {
                    GUIAutopetOptions.open(c, trigger.getOptions(),
                            (optionCtx, option) -> choosePet(optionCtx, trigger, option, 3));
                }
            });
        }
    }

    private static void choosePet(ViewContext ctx, AutopetTrigger trigger, @Nullable String option, int menusToRules) {
        GUIAutopetOptions.open(ctx, AutopetOptions.PET, (petCtx, pet) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) petCtx.player();
            DatapointAutopet.AutopetData data = Autopet.data(player);
            if (data.getRules().size() < data.getUnlockedRules()) {
                data.getRules().add(new AutopetRule(ItemType.valueOf(pet), trigger, option, List.of()));
                Autopet.save(player);
            }
            petCtx.navigator().popTo(menusToRules);
        });
    }
}
