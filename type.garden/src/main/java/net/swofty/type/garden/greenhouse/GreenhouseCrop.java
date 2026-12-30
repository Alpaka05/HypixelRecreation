package net.swofty.type.garden.greenhouse;

import net.swofty.commons.skyblock.item.Rarity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

/**
 * Something that stands on a plant slot.
 *
 * @param mutation  whether it appears by itself between the right plants
 * @param stages    growth cycles until it can be harvested
 * @param spread    how many of the surrounding slots have to hold which plant for the mutation to appear
 * @param condition a requirement that is not about certain plants
 * @param chance    probability per growth cycle that the mutation appears where it fits
 * @param drops     crops of a harvest before any bonus
 */
public record GreenhouseCrop(String id, String displayName, Rarity rarity, boolean mutation, int size, int stages, @Nullable String surface,
                             boolean needsWater, Map<String, Integer> spread, @Nullable Condition condition, double chance,
                             Map<String, Integer> drops, Set<GreenhouseEffect> effects, long analysisCoins, int analysisCopper,
                             int firstAnalysisCopper) {

    public enum Condition {
        ALONE,
        ALL_POSITIVE_EFFECTS,
        /** Comes from two Blastberries that are harvested next to a Turtlellini. */
        EXPLOSION,
        UNAVAILABLE
    }

    /** Dead Plants, Fermento and fire only serve as ingredients. */
    static GreenhouseCrop ingredient(String id) {
        return new GreenhouseCrop(id, id, Rarity.COMMON, false, 1, 0, null, false, Map.of(), null, 0, Map.of(), Set.of(), 0, 0, 0);
    }

    boolean isIngredient() {
        return !mutation && drops.isEmpty();
    }
}
