package net.swofty.type.skyblockgeneric.fishing.registry;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.swofty.commons.ServerType;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;

public record FishingTableDefinition(
    String id,
    List<String> regions,
    List<ServerType> servers,
    List<FishingMedium> mediums,
    List<LootEntry> items,
    List<LootEntry> treasures,
    List<LootEntry> junk,
    List<SeaCreatureRoll> seaCreatures
) {
    public record LootEntry(String itemId, double chance, int amount, int maxAmount, double skillXp) {
        public int rollAmount() {
            return ThreadLocalRandom.current().nextInt(amount, maxAmount + 1);
        }
    }

    public record SeaCreatureRoll(String seaCreatureId, double chance) {
    }
}
