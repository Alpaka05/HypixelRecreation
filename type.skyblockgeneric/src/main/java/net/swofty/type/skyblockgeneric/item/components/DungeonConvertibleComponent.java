package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;

/** An item that is no Dungeon item by itself but can be converted into one. */
@Getter
@RequiredArgsConstructor
public class DungeonConvertibleComponent extends SkyBlockItemComponent {
    private final UpgradeRequirement cost;
}
