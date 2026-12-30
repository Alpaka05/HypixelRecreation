package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags.GUISack;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class SackComponent extends SkyBlockItemComponent {
    @Getter
    private final List<ItemType> validItems;
    @Getter
    private final int maxCapacity;

    /** A Pocket Sack-in-a-Sack adds twice the capacity the sack had at first. */
    public static final int MAX_POCKET_SACKS = 3;
    private static final int CAPACITY_PER_POCKET_SACK = 2;

    public SackComponent(List<String> items, int maxCapacity) {
        this.validItems = items.stream()
                .map(ItemType::valueOf)
                .toList();
        this.maxCapacity = maxCapacity;
        addInheritedComponent(new TrackedUniqueComponent());
        addInheritedComponent(new InteractableComponent(this::onInteract, null, null));
    }

    public int getCapacity(SkyBlockItem sack) {
        return maxCapacity * (1 + CAPACITY_PER_POCKET_SACK * sack.getAttributeHandler().getPocketSacks());
    }

    public String withCapacity(SkyBlockItem sack, String loreLine) {
        if (sack.getAttributeHandler().getPocketSacks() == 0 || !loreLine.contains("Capacity:")) return loreLine;
        return loreLine.replace(StringUtility.commaify(maxCapacity), StringUtility.commaify(getCapacity(sack)));
    }

    private void onInteract(SkyBlockPlayer player, SkyBlockItem item) {
        player.openView(new GUISack(item.getItemType(), false));
    }
}
