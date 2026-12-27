package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class SlayerLevelCause extends SkyBlockLevelCauseAbstr {
    private final int xp;

    @Override
    public double xpReward() {
        return xp;
    }

    @Override
    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
        return true;
    }
}
