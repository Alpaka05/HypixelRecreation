package net.swofty.type.skyblockgeneric.levels;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** The sections of the "Ways to Level Up" menu. Skill Related is split up into its own menu. */
@Getter
@RequiredArgsConstructor
public enum SkyBlockLevelCategory {
    CORE("Core", Material.NETHER_STAR, null),
    EVENT("Event", Material.CLOCK, null),
    DUNGEON("Dungeon", Material.WITHER_SKELETON_SKULL, null),
    ESSENCE_SHOP("Essence Shop", Material.NETHER_WART, null),
    SLAYING("Slaying", Material.GOLDEN_SWORD, null),
    SKILL_RELATED("Skill Related", Material.DIAMOND_SWORD, null),
    MISCELLANEOUS("Miscellaneous", Material.MAP, null),
    STORY("Story", Material.WRITABLE_BOOK, null),

    MINING("Mining", Material.STONE_PICKAXE, SKILL_RELATED),
    FARMING("Farming", Material.GOLDEN_HOE, SKILL_RELATED),
    FISHING("Fishing", Material.FISHING_ROD, SKILL_RELATED),
    FORAGING("Foraging", Material.JUNGLE_SAPLING, SKILL_RELATED);

    private final String displayName;
    private final Material icon;
    private final @Nullable SkyBlockLevelCategory parent;

    public List<SkyBlockLevelCategory> getChildren() {
        return childrenOf(this);
    }

    public static List<SkyBlockLevelCategory> childrenOf(@Nullable SkyBlockLevelCategory parent) {
        return Arrays.stream(values()).filter(category -> category.parent == parent).toList();
    }

    public List<SkyBlockLevelTask> getTasks() {
        return Arrays.stream(SkyBlockLevelTask.values())
                .filter(task -> task.getCategory() == this || task.getCategory().getParent() == this).toList();
    }
}
