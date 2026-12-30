package net.swofty.type.skyblockgeneric.community.project;

import java.util.Map;

/**
 * What all players together did for a project.
 *
 * @param components  the contributions by the index of their component
 * @param completedAt 0 until the goal was reached
 */
public record CityProjectProgress(long contributions, Map<Integer, Long> components, long completedAt) {
    public static final CityProjectProgress NONE = new CityProjectProgress(0, Map.of(), 0);

    public Stage stage(long now) {
        if (completedAt == 0) return Stage.CONTRIBUTING;
        return now < releasedAt() ? Stage.BEING_BUILT : Stage.RELEASED;
    }

    public long releasedAt() {
        return completedAt + CityProjectRegistry.getBuildingTime().toMillis();
    }

    public enum Stage {
        CONTRIBUTING,
        BEING_BUILT,
        RELEASED
    }
}
