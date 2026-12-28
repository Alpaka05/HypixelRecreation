package net.swofty.type.skyblockgeneric.fishing.registry;

import java.util.List;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;

public record FishingTableDefinition(
    String id,
    List<String> regions,
    List<FishingMedium> mediums,
    List<LootEntry> items,
    List<LootEntry> treasures,
    List<LootEntry> junk,
    List<SeaCreatureRoll> seaCreatures
) {
    public record LootEntry(String itemId, double chance, int amount, int maxAmount, double skillXp, TreasureTier tier) {
        public static final String COINS = "COINS";

        public LootEntry(String itemId, double chance, int amount, double skillXp) {
            this(itemId, chance, amount, amount, skillXp, TreasureTier.GOOD);
        }
    }

    /** {@code chance} is the weight of this creature once Sea Creature Chance has succeeded. */
    public record SeaCreatureRoll(String seaCreatureId, double chance) {
    }
}
