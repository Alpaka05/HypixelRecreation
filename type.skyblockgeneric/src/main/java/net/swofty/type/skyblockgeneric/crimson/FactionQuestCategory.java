package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;

@Getter
@RequiredArgsConstructor
public enum FactionQuestCategory {
    FISHING("Fishing", "fishing", Material.FISHING_ROD),
    RESCUE("Rescue", "rescue", Material.PAINTING),
    MINIBOSS("Miniboss", "miniboss", Material.WITHER_SKELETON_SKULL),
    FETCH("Fetch", "fetch", Material.CHEST),
    DOJO("Dojo", "Dojo", Material.STICK);

    private final String displayName;
    private final String chatName;
    private final Material icon;
}
