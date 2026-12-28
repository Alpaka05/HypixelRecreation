package net.swofty.type.skyblockgeneric.item.set;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The tiers of the Kuudra fight and of its armor sets. A tiered piece counts towards the set of its basic counterpart. */
@Getter
@RequiredArgsConstructor
public enum KuudraTier {
    BASIC("Basic", ItemType.KUUDRA_TIER_KEY, 0, 20),
    HOT("Hot", ItemType.KUUDRA_HOT_TIER_KEY, 1_000, 40),
    BURNING("Burning", ItemType.KUUDRA_BURNING_TIER_KEY, 3_000, 60),
    FIERY("Fiery", ItemType.KUUDRA_FIERY_TIER_KEY, 7_000, 80),
    INFERNAL("Infernal", ItemType.KUUDRA_INFERNAL_TIER_KEY, 12_000, 100);

    private static final List<String> SETS = List.of("CRIMSON", "AURORA", "TERROR", "HOLLOW", "FERVOR");
    private static final List<String> PIECES = List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");
    private static final Map<ItemType, TieredPiece> TIERED_PIECES = new EnumMap<>(ItemType.class);

    private final String displayName;
    private final ItemType key;
    private final int requiredReputation;
    private final int skyBlockXp;

    static {
        for (KuudraTier tier : values()) {
            String prefix = tier == BASIC ? "" : tier.name() + "_";
            for (String set : SETS) {
                for (String piece : PIECES) {
                    ItemType basic = ItemType.valueOf(set + "_" + piece);
                    TIERED_PIECES.put(ItemType.valueOf(prefix + basic.name()), new TieredPiece(basic, tier));
                }
            }
        }
    }

    public static @Nullable ItemType basicPiece(@Nullable ItemType type) {
        if (type == null) return null;
        TieredPiece piece = TIERED_PIECES.get(type);
        return piece == null ? type : piece.basic();
    }

    public static KuudraTier of(ItemType type) {
        TieredPiece piece = TIERED_PIECES.get(type);
        return piece == null ? BASIC : piece.tier();
    }

    public static boolean isKuudraArmor(ItemType type) {
        return TIERED_PIECES.containsKey(type);
    }

    public int number() {
        return ordinal() + 1;
    }

    /** Beating a higher tier of the boss also counts for the ones below it. */
    public boolean isCompletedBy(SkyBlockPlayer player) {
        Map<String, Long> completions = completions(player).getValue();
        return Arrays.stream(values())
                .filter(tier -> tier.compareTo(this) >= 0)
                .anyMatch(tier -> completions.containsKey(tier.name()));
    }

    public void addCompletion(SkyBlockPlayer player) {
        DatapointMapStringLong datapoint = completions(player);
        Map<String, Long> completions = new HashMap<>(datapoint.getValue());
        completions.put(name(), countCompletions(player) + 1);
        datapoint.setValue(completions);
    }

    public long countCompletions(SkyBlockPlayer player) {
        // Counts read back from JSON are integers, whatever the map claims to hold.
        Map<String, ? extends Number> stored = completions(player).getValue();
        Number count = stored.get(name());
        return count == null ? 0 : count.longValue();
    }

    private static DatapointMapStringLong completions(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.KUUDRA_COMPLETIONS, DatapointMapStringLong.class);
    }

    private record TieredPiece(ItemType basic, KuudraTier tier) {
    }
}
