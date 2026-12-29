package net.swofty.type.skyblockgeneric.levels;

import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.levels.causes.FixedLevelCause;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * One thing that is worth SkyBlock XP exactly once.
 *
 * @param key       stored in the profile, so it must never change
 * @param group     what the step is listed under in the menu of its task
 * @param completed tells from the player's data whether the step is done, null if only its system can tell
 */
public record SkyBlockLevelStep(String key, SkyBlockLevelCauseAbstr cause, String group, String name,
                                @Nullable Predicate<SkyBlockPlayer> completed) {

    public static SkyBlockLevelStep of(String key, double xp, String group, String name,
                                       @Nullable Predicate<SkyBlockPlayer> completed) {
        return new SkyBlockLevelStep(key, new FixedLevelCause(xp), group, name, completed);
    }

    public static SkyBlockLevelStep of(String key, double xp, String name, @Nullable Predicate<SkyBlockPlayer> completed) {
        return of(key, xp, name, name, completed);
    }
}
