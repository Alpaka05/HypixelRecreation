package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.util.List;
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
import net.swofty.type.skyblockgeneric.gui.inventories.experiments.RNGMeterGuiSupport;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterReward;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterService;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterState;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerRNGMeter;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUISlayerRNGMeters extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Slayer RNG Meter", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 40);
        Components.back(layout, 39, ctx);
        layout.slot(4, ItemStacks.item(Material.ITEM_FRAME, Text.of("<d>Slayer RNG Meters"), List.of(
            Text.of("<7>Your <d>Slayer RNG Meters <7>fill with"),
            Text.of("<d>Slayer XP <7>every time you defeat a"),
            Text.of("<a>Tier III Boss <7>or higher!"),
            Text.empty(),
            Text.of("<7>When your meter is full, your"),
            Text.of("<7>selected drop will be guaranteed to"),
            Text.of("<7>drop the next time you defeat the"),
            Text.of("<7>boss!"))));

        int slot = 19;
        for (SlayerType type : GUISlayer.ORDER) {
            SlayerDefinition definition = SlayerRegistry.get(type);
            layout.slot(slot++, (s, c) -> meterItem((SkyBlockPlayer) c.player(), type), (click, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                if (definition != null && SlayerRNGMeter.unlocked(player.getSlayerData(), type)) {
                    c.push(new GUISlayerRNGMeter(SlayerRNGMeter.of(definition, player.getSlayerData())));
                }
            });
        }
    }

    static ItemStack.Builder meterItem(SkyBlockPlayer player, SlayerType type) {
        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null || !SlayerRNGMeter.unlocked(player.getSlayerData(), type)) {
            return ItemStacks.item(type.menuMaterial(), Text.of("<d>RNG Meter"), List.of(
                Text.of("<8>{}", type.displayName()),
                Text.empty(),
                Text.of("<c>Slay {} III!", type.displayName())));
        }
        SlayerRNGMeter meter = SlayerRNGMeter.of(definition, player.getSlayerData());
        RNGMeterState state = RNGMeterService.get(player, meter);
        RNGMeterReward selected = RNGMeterGuiSupport.selectedReward(meter, state);
        return ItemStacks.item(type.menuMaterial(), Text.of("<d>RNG Meter"), List.of(
            Text.of("<8>{}", type.displayName()),
            Text.empty(),
            Text.of("<7>Selected Drop"),
            selected == null ? Text.of("<c>None") : selected.displayName(),
            Text.empty(),
            selected == null
                ? Text.of("<7>Stored Slayer XP: <d>{}", SlayerFormat.commas(Math.round(state.storedXp())))
                : Text.of(RNGMeterGuiSupport.progressBar(state, selected)),
            Text.empty(),
            Text.of("<e>Click to view!")));
    }
}
