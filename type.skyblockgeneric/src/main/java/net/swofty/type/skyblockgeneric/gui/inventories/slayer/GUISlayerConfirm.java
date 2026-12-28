package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.util.List;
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
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUISlayerConfirm extends StatelessView {
    private final SlayerType type;
    private final SlayerTier tier;

    public GUISlayerConfirm(SlayerType type, SlayerTier tier) {
        this.type = type;
        this.tier = tier;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Confirm", InventoryType.CHEST_3_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        layout.slot(11, ItemStacks.item(Material.LIME_TERRACOTTA, Text.of("<a>Confirm"), List.of(
            Text.of("<7>Kill {} to spawn the boss!", type.pluralMobName()),
            Text.empty(),
            Text.of("<e>Click to start quest!")
        )), (click, c) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) c.player();
            SlayerService.StartResult result = SlayerService.startQuest(player, type, tier);
            if (!result.success()) {
                player.sendMessage("<c>{}", result.message());
            }
            player.closeInventory();
        });
        layout.slot(15, ItemStacks.item(Material.RED_TERRACOTTA, Text.of("<c>Cancel"), List.of()),
            (click, c) -> c.backOrClose());
    }
}
