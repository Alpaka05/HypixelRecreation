package net.swofty.type.skyblockgeneric.fishing.registry;

import java.util.List;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.fishing.tag.FishingTag;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFisherRank;
import org.jetbrains.annotations.Nullable;

public record SeaCreatureDefinition(
    String id,
    int requiredFishingLevel,
    double skillXp,
    @Nullable TrophyFisherRank requiredTrophyRank,
    List<FishingTag> tags,
    double weight,
    double fixedChance,
    @Nullable String requiredBaitId
) {
    public boolean hasTag(FishingTag tag) {
        return tags.contains(tag);
    }

    public boolean hasTag(String tagId) {
        return tags.stream().anyMatch(tag -> tag.id().equals(tagId));
    }

    public boolean isAvailable(FishingContext context) {
        if (requiredBaitId != null && (context.bait() == null || !requiredBaitId.equals(context.bait().getItemId()))) {
            return false;
        }
        for (FishingTag tag : tags) {
            if (!tag.isAvailable(context)) {
                return false;
            }
        }
        return true;
    }
}
