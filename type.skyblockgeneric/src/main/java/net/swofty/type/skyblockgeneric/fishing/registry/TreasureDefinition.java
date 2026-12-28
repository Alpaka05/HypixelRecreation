package net.swofty.type.skyblockgeneric.fishing.registry;

import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;

public record TreasureDefinition(TreasureTier tier, String itemId, double weight, int amount, int maxAmount, double skillXp) {
    public static final String COINS = "COINS";
}
