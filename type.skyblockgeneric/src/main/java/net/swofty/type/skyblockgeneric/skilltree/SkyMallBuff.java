package net.swofty.type.skyblockgeneric.skilltree;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Random;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public enum SkyMallBuff {
    MINING_SPEED(5, "Gain <6>+100⸕ Mining Speed<f>."),
    MINING_FORTUNE(5, "Gain <6>+50☘ Mining Fortune<f>."),
    POWDER(5, "Gain <a>+15% <f>more Powder while mining."),
    ABILITY_COOLDOWN(5, "<a>-20%<f> Pickaxe Ability cooldowns."),
    GOBLINS(1, "<a>10x <f>chance to find Golden and Diamond Goblins."),
    TITANIUM(1, "Gain <a>5x <9>Titanium <f>drops.");

    private static final int TOTAL_WEIGHT = 22;

    private final int weight;
    private final String description;

    /**
     * Derived from the player and the day, so it is the same on every server without being stored.
     */
    public static SkyMallBuff forDay(UUID player, long skyBlockDay) {
        int roll = new Random(player.hashCode() * 31L + skyBlockDay).nextInt(TOTAL_WEIGHT);
        for (SkyMallBuff buff : values()) {
            roll -= buff.weight;
            if (roll < 0) return buff;
        }
        throw new IllegalStateException("Sky Mall weights do not add up to " + TOTAL_WEIGHT);
    }
}
