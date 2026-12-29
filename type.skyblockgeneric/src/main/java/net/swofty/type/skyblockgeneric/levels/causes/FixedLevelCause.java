package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;

@RequiredArgsConstructor
public final class FixedLevelCause extends SkyBlockLevelCauseAbstr {
    private final double xpReward;

    @Override
    public double xpReward() {
        return xpReward;
    }
}
