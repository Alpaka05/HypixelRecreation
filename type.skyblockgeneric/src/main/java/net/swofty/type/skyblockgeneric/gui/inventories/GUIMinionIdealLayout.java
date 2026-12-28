package net.swofty.type.skyblockgeneric.gui.inventories;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;

@RequiredArgsConstructor
public class GUIMinionIdealLayout extends StatelessView {
    private static final int CENTER_SLOT = 22;
    private static final int RANGE = 2;

    private final IslandMinionData.IslandMinion minion;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(Text.key("gui_minion.ideal_layout"), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Text title = Text.key("gui_minion.title", minion.getMinion().getDisplay(), StringUtility.getAsRomanNumeral(minion.getTier()));
        layout.slot(48, ItemStacks.lore(ItemStacks.named(Material.ARROW, "<a>Go Back"), "<7>To {}", title),
                (_, c) -> new GUIMinion(minion).open(c.player()));

        MinionAction action = minion.getMinion().asSkyBlockMinion().getAction();
        for (int z = -RANGE; z <= RANGE; z++) {
            for (int x = -RANGE; x <= RANGE; x++) {
                Block block = action.getIdealBlock(x, z);
                Material material = block.compare(Block.WATER) ? Material.WATER_BUCKET : Material.fromKey(block.key());
                layout.slot(CENTER_SLOT + z * 9 + x, block.air() || material == null
                        ? ItemStacks.named(Material.WHITE_STAINED_GLASS_PANE, "<f>Air")
                        : ItemStacks.named(material, "<f>{}", StringUtility.toNormalCase(block.key().value())));
            }
        }
        layout.slot(CENTER_SLOT, ItemStacks.head(minion.getMinionTier().texture(), "<9>{}", title));
    }
}
