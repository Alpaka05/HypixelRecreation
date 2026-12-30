package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIEnrichmentSwapper extends StatelessView {
    private static final int[] SLOTS = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24, 30, 32};

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Accessory Enrichment Swapper", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        List<ItemModifier> enrichments = ItemModifier.ofGroup(ItemModifier.Group.ENRICHMENT);
        for (int index = 0; index < enrichments.size(); index++) {
            ItemModifier enrichment = enrichments.get(index);
            layout.slot(SLOTS[index], ItemStacks.lore(new SkyBlockItem(enrichment.getItem()).getDisplayItem(),
                    List.of(Text.of("<e>Click to swap!"))), (_, viewCtx) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) viewCtx.player();
                if (swap(player, enrichment)) player.playSuccessSound();
                player.closeInventory();
            });
        }
    }

    /** Uses up one swapper and moves every enriched accessory of the bag to the chosen enrichment. */
    static boolean swap(SkyBlockPlayer player, ItemModifier enrichment) {
        DatapointAccessoryBag datapoint = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.ACCESSORY_BAG, DatapointAccessoryBag.class);
        List<SkyBlockItem> enriched = datapoint.getValue().getAllAccessories().stream()
                .filter(accessory -> ItemModifier.appliedOf(accessory, ItemModifier.Group.ENRICHMENT) != null)
                .toList();
        if (enriched.isEmpty()) {
            player.sendMessage("<c>You don't have any enriched accessories in your accessory bag!");
            return false;
        }
        if (player.getAmountInInventory(ItemType.ACCESSORY_ENRICHMENT_SWAPPER) < 1) return false;

        player.takeItem(ItemType.ACCESSORY_ENRICHMENT_SWAPPER, 1);
        enriched.forEach(enrichment::applyTo);
        datapoint.setValue(datapoint.getValue());
        return true;
    }
}
