package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

public class AccessoryComponent extends SkyBlockItemComponent {
    public AccessoryComponent() {
        addInheritedComponent(new ExtraRarityComponent(item -> {
            ItemType type = item.getAttributeHandler().getPotentialType();
            return type != null && AccessoryRegistry.isDungeonAccessory(type) ? "DUNGEON ACCESSORY" : "ACCESSORY";
        }));
        addInheritedComponent(new TrackedUniqueComponent());
        addInheritedComponent(new ConstantStatisticsComponent());
    }
}
