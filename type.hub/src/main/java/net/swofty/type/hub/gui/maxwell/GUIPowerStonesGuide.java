package net.swofty.type.hub.gui.maxwell;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class GUIPowerStonesGuide extends StatelessView {
    private static final List<BagPower> STONE_POWERS = Arrays.stream(BagPower.values())
            .filter(power -> power.getStone() != null)
            .sorted(Comparator.comparing(BagPower::getDisplayName)).toList();

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Power Stones Guide", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
        for (int row = 1; row <= 4; row++) {
            for (int column = 1; column <= 7; column++) {
                int index = (row - 1) * 7 + column - 1;
                layout.slot(row * 9 + column, (_, c) -> index < STONE_POWERS.size()
                        ? guideItem((SkyBlockPlayer) c.player(), STONE_POWERS.get(index))
                        : ItemStack.AIR.builder());
            }
        }
    }

    private static ItemStack.Builder guideItem(SkyBlockPlayer player, BagPower power) {
        ItemType stone = power.getStone();
        List<Text> lore = new ArrayList<>(List.of(
                Text.of("<8>{}", power.getTier().getDisplayName()),
                Text.empty(),
                Text.of("<7>Power stone:"),
                Text.of("<color:{}>{}", stone.rarity.getColor(), new SkyBlockItem(stone).getCleanName()),
                Text.empty(),
                Text.of("<7>Source:")));
        power.getSource().forEach(line -> lore.add(Text.of("<f>" + line)));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Combat level required: <a>{}", StringUtility.getAsRomanNumeral(power.getCombatLevel())));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Learned: {}", player.getAccessoryPowers().getLearned().contains(power)
                ? Text.of("<a>Yes ✔") : Text.of("<c>Not Yet ✖")));
        return ItemStacks.text(GUIMaxwell.icon(player, power), Text.of("<a>{}", power.getDisplayName()), lore);
    }
}
