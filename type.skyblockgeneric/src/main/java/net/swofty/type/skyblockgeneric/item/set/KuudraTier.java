package net.swofty.type.skyblockgeneric.item.set;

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

/** The prestige tiers of the Kuudra armor sets. A tiered piece counts towards the set of its basic counterpart. */
public enum KuudraTier {
    BASIC,
    HOT,
    BURNING,
    FIERY,
    INFERNAL;

    private static final List<String> SETS = List.of("CRIMSON", "AURORA", "TERROR", "HOLLOW", "FERVOR");
    private static final List<String> PIECES = List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");
    private static final Map<ItemType, TieredPiece> TIERED_PIECES = new EnumMap<>(ItemType.class);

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

    /** Beating a higher tier of the boss also counts for the ones below it. */
    public boolean isCompletedBy(SkyBlockPlayer player) {
        Map<String, Long> completions = completions(player).getValue();
        return Arrays.stream(values())
                .filter(tier -> tier.compareTo(this) >= 0)
                .anyMatch(tier -> completions.containsKey(tier.name()));
    }

    public void addCompletion(SkyBlockPlayer player) {
        DatapointMapStringLong datapoint = completions(player);
        // Counts read back from JSON are integers, whatever the map claims to hold.
        Map<String, ? extends Number> stored = datapoint.getValue();
        Number count = stored.get(name());
        Map<String, Long> completions = new HashMap<>(datapoint.getValue());
        completions.put(name(), count == null ? 1 : count.longValue() + 1);
        datapoint.setValue(completions);
    }

    private static DatapointMapStringLong completions(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.KUUDRA_COMPLETIONS, DatapointMapStringLong.class);
    }

    private record TieredPiece(ItemType basic, KuudraTier tier) {
    }
}
