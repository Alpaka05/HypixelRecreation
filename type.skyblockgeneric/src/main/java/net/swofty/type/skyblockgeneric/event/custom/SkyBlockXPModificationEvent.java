package net.swofty.type.skyblockgeneric.event.custom;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.event.trait.PlayerInstanceEvent;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public class SkyBlockXPModificationEvent implements PlayerInstanceEvent {
    private final SkyBlockPlayer player;
    /** What the experience was gained for, null if a profile was brought up to date. */
    private final @Nullable SkyBlockLevelTask task;
    private final double oldXP;
    private final double newXP;
}
