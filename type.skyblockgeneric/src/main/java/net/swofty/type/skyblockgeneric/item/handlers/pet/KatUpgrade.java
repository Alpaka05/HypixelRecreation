package net.swofty.type.skyblockgeneric.item.handlers.pet;

import net.swofty.commons.skyblock.item.ItemType;

import java.util.Collections;
import java.util.Map;

public record KatUpgrade(long time, int coins, Map<ItemType, Integer> items) {
    private static final double DISCOUNT_PER_LEVEL = 0.003;

    public KatUpgrade {
        items = Collections.unmodifiableMap(items);
    }

    public int coinsAtLevel(int petLevel) {
        return (int) Math.round(coins * (1 - DISCOUNT_PER_LEVEL * petLevel));
    }
}
