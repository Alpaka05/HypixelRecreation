package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.commons.text.Text;
import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingShipPartSlot;

@Getter
public class FishingShipPartComponent extends net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent {
    private final String itemId;
    private final String displayName;
    private final FishingShipPartSlot slot;
    private final String texture;
    private final double fishingWisdom;

    public FishingShipPartComponent(String itemId, String displayName, FishingShipPartSlot slot, String texture, double fishingWisdom) {
        this.itemId = itemId;
        ItemType type = ItemType.get(itemId);
        this.displayName = displayName == null || displayName.isBlank()
            ? (type == null ? itemId : type.getDisplayName())
            : displayName;
        this.slot = slot;
        this.texture = texture;
        this.fishingWisdom = fishingWisdom;

        addInheritedComponent(new CustomDisplayNameComponent(ignored -> Text.parseLenient(this.displayName)));
        if (texture != null && !texture.isBlank()) {
            addInheritedComponent(new SkullHeadComponent(ignored -> texture));
        }
    }
}
