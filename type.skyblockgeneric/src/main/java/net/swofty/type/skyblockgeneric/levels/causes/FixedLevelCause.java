package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public final class FixedLevelCause extends SkyBlockLevelCauseAbstr {
    private final double xpReward;

    @Override
    public double xpReward() {
        return xpReward;
    }

    @Override
    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
        return true;
    }
}
