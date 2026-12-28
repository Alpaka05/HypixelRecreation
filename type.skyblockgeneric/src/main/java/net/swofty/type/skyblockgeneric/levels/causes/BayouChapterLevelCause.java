package net.swofty.type.skyblockgeneric.levels.causes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapter;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@Getter
@RequiredArgsConstructor
public final class BayouChapterLevelCause extends SkyBlockLevelCauseAbstr {
    private final BayouChapter chapter;

    @Override
    public double xpReward() {
        return chapter.getSkyBlockXp();
    }

    @Override
    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
        return true;
    }
}
