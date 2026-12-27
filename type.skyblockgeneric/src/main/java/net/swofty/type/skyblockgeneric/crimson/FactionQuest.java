package net.swofty.type.skyblockgeneric.crimson;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import org.json.JSONObject;

@Getter
@AllArgsConstructor
public class FactionQuest {
    private final FactionQuestCategory category;
    private final FactionQuestRank rank;
    private final CrimsonFaction faction;
    private final String target;
    private final int amount;
    @Setter
    private int progress;
    @Setter
    private boolean claimed;

    public FactionQuest(FactionQuestCategory category, FactionQuestRank rank, CrimsonFaction faction,
                        String target, int amount) {
        this(category, rank, faction, target, amount, 0, false);
    }

    public boolean isComplete() {
        return progress >= amount;
    }

    public String getTargetName() {
        return switch (category) {
            case FISHING -> {
                TrophyFishDefinition fish = FishingRegistry.getTrophyFish(target);
                yield fish == null ? StringUtility.toNormalCase(target) : fish.displayName();
            }
            case DOJO -> DojoTest.valueOf(target).getDisplayName();
            case FETCH -> {
                ItemType type = ItemType.get(target);
                yield type == null ? StringUtility.toNormalCase(target) : type.getDisplayName();
            }
            case RESCUE, MINIBOSS -> target;
        };
    }

    public JSONObject toJson() {
        return new JSONObject()
                .put("category", category.name())
                .put("rank", rank.name())
                .put("faction", faction.name())
                .put("target", target)
                .put("amount", amount)
                .put("progress", progress)
                .put("claimed", claimed);
    }

    public static FactionQuest fromJson(JSONObject json) {
        return new FactionQuest(
                FactionQuestCategory.valueOf(json.getString("category")),
                FactionQuestRank.valueOf(json.getString("rank")),
                CrimsonFaction.valueOf(json.getString("faction")),
                json.getString("target"),
                json.getInt("amount"),
                json.getInt("progress"),
                json.getBoolean("claimed"));
    }
}
