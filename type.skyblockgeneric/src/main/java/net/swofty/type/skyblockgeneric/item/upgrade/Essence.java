package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum Essence {
    WITHER("Wither Essence", SkyBlockDataHandler.Data.WITHER_ESSENCE),
    UNDEAD("Undead Essence", SkyBlockDataHandler.Data.UNDEAD_ESSENCE),
    SPIDER("Spider Essence", SkyBlockDataHandler.Data.SPIDER_ESSENCE),
    DRAGON("Dragon Essence", SkyBlockDataHandler.Data.DRAGON_ESSENCE),
    GOLD("Gold Essence", SkyBlockDataHandler.Data.GOLD_ESSENCE),
    DIAMOND("Diamond Essence", SkyBlockDataHandler.Data.DIAMOND_ESSENCE),
    ICE("Ice Essence", SkyBlockDataHandler.Data.ICE_ESSENCE),
    CRIMSON("Crimson Essence", SkyBlockDataHandler.Data.CRIMSON_ESSENCE),
    FOREST("Forest Essence", SkyBlockDataHandler.Data.FOREST_ESSENCE),
    FOSSIL("Fossil Essence", SkyBlockDataHandler.Data.FOSSIL_ESSENCE);

    private static final long MAXIMUM = 2_000_000_000L;
    private static final String ITEM_SUFFIX = "_ESSENCE";

    private final String displayName;
    private final SkyBlockDataHandler.Data data;

    public static @Nullable Essence byName(String name) {
        for (Essence essence : values()) {
            if (essence.name().equalsIgnoreCase(name)) return essence;
        }
        return null;
    }

    /** Essence drops as an item but is only ever owned as a currency. */
    public static @Nullable Essence byItem(@Nullable ItemType item) {
        return item != null && item.name().endsWith(ITEM_SUFFIX)
                ? byName(item.name().substring(0, item.name().length() - ITEM_SUFFIX.length())) : null;
    }

    public long get(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    public void add(SkyBlockPlayer player, long amount) {
        DatapointLong datapoint = datapoint(player);
        datapoint.setValue(Math.clamp(datapoint.getValue() + amount, 0L, MAXIMUM));
    }

    private DatapointLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(data, DatapointLong.class);
    }
}
