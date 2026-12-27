package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class CrimsonReputationLevelCause extends SkyBlockLevelCauseAbstr {
    private final ReputationTier tier;

    @Override
    public double xpReward() {
        return tier.getSkyBlockXP();
    }

    @Override
    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
        return true;
    }
}
