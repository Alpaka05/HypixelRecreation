package net.swofty.type.skyblockgeneric.bestiary;

import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * @param tierKills the total kills each tier takes, up to the last tier the family can reach
 * @param mobIds    the ids whose kills count for the family, empty when none of its mobs exist here
 * @param pest      whether the tiers give Farming Fortune instead of bonuses against the mob
 */
public record BestiaryFamily(String id, String categoryName, String name, String color, GUIMaterial icon,
                             List<Integer> tierKills, @Nullable String description, List<String> mobIds, boolean pest) {
    public BestiaryFamily {
        tierKills = List.copyOf(tierKills);
        mobIds = List.copyOf(mobIds);
        if (tierKills.isEmpty()) throw new IllegalArgumentException(id + " has no tiers");
    }

    public int maxTier() {
        return tierKills.size();
    }

    public int maxKills() {
        return tierKills.getLast();
    }

    public int tier(int kills) {
        int tier = 0;
        while (tier < maxTier() && kills >= tierKills.get(tier)) tier++;
        return tier;
    }

    /** Total kills of {@code tier}, 0 for a family that has not reached its first one. */
    public int killsOf(int tier) {
        return tier == 0 ? 0 : tierKills.get(tier - 1);
    }

    public Text displayName(int tier) {
        return tier == 0 ? Text.of(color + "{}", name) : Text.of(color + "{} {:roman}", name, tier);
    }
}
