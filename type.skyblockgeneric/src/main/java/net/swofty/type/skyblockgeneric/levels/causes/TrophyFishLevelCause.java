package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class TrophyFishLevelCause extends SkyBlockLevelCauseAbstr {
    private final TrophyTier tier;

    public static String key(String fishId, TrophyTier tier) {
        return "trophy-fish-" + fishId + "-" + tier.name();
    }

    @Override
    public double xpReward() {
        return switch (tier) {
            case BRONZE -> 4;
            case SILVER -> 8;
            case GOLD -> 16;
            case DIAMOND -> 32;
        };
    }

    @Override
    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
        return true;
    }
}
