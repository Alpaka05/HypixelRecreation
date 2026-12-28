package net.swofty.type.dungeonhub.race;

import lombok.Getter;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.race.Race;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Locale;

@Getter
public class DungeonHubRace implements Race {
    private static final Pos START = new Pos(-20, 86, 0);

    private final Course course;
    private final Setting setting;
    private final boolean runback;
    /** Seconds to beat, slowest first. */
    private final List<Integer> objectives;

    public DungeonHubRace(Course course, Setting setting, boolean runback) {
        this.course = course;
        this.setting = setting;
        this.runback = runback;
        this.objectives = (runback ? course.runbackObjectives : course.objectives).get(setting.ordinal());
    }

    @Override
    public String getId() {
        return ("dungeon_hub_" + course + "_" + setting + (runback ? "_with_return" : "_no_return")).toLowerCase(Locale.ROOT);
    }

    @Override
    public String getTitle() {
        return "<6><l>" + course.displayName.toUpperCase(Locale.ROOT) + " RACE";
    }

    @Override
    public Point startPosition() {
        return START;
    }

    @Override
    public Point endPosition() {
        return runback ? START : course.finish;
    }

    @Override
    public List<Point> getCheckpoints() {
        return runback ? List.of(course.finish) : List.of();
    }

    @Override
    public void onCheckpoint(SkyBlockPlayer player, int checkpointIndex, long time) {
        player.sendMessage("{} <a>You reached the other end! Now go back to the start!", Text.parse(getTitle()));
    }

    @Override
    public void onFinish(SkyBlockPlayer player, long time, boolean isBest) {
        player.sendMessage(Text.of("{} <e>Race finished in {}!", Text.parse(getTitle()), format(time))
                .appendIf(isBest, " <d>New record!"));
    }

    @Override
    public int timeLimit() {
        return 0;
    }

    @Override
    public boolean allowsAbility(String abilityId) {
        return switch (setting) {
            case ANYTHING -> true;
            case NO_PEARLS -> !abilityId.equals("ENDER_WARP");
            case NO_ABILITIES, NOTHING -> false;
        };
    }

    @Override
    public boolean allowsGrapplingHook() {
        return setting != Setting.NOTHING;
    }

    public long bestTime(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.RACE_BEST_TIME, DatapointMapStringLong.class)
                .getValue().getOrDefault(getId(), Long.MAX_VALUE);
    }

    public int completedObjectives(long bestTime) {
        return (int) objectives.stream().filter(seconds -> bestTime <= seconds * 1_000L).count();
    }

    public boolean isCompleted(SkyBlockPlayer player) {
        return completedObjectives(bestTime(player)) == objectives.size();
    }

    static String format(long time) {
        return String.format("%02d:%05.2f", time / 60000, (time % 60000) / 1000.0);
    }

    @Getter
    public enum Setting {
        ANYTHING("Anything"),
        NO_PEARLS("No Pearls"),
        NO_ABILITIES("No Abilities"),
        NOTHING("Nothing at all");

        private final String displayName;

        Setting(String displayName) {
            this.displayName = displayName;
        }
    }

    @Getter
    public enum Course {
        CRYSTAL_CORE("Crystal Core", new Pos(5, 11, -3),
                List.of(List.of(40, 30, 24, 16), List.of(50, 40, 30, 20), List.of(65, 50, 38, 25), List.of(100, 80, 60, 45)),
                List.of(List.of(46, 38, 30, 22), List.of(65, 50, 38, 30), List.of(100, 80, 60, 45), List.of(160, 135, 110, 90))),
        GIANT_MUSHROOM("Giant Mushroom", new Pos(-1, 23, 101),
                List.of(List.of(50, 40, 30, 20), List.of(65, 50, 38, 25), List.of(90, 70, 50, 36), List.of(100, 80, 60, 45)),
                List.of(List.of(90, 70, 50, 35), List.of(100, 80, 60, 45), List.of(120, 100, 80, 60), List.of(140, 120, 100, 90))),
        PRECURSOR_RUINS("Precursor Ruins", new Pos(-137, 21, -3),
                List.of(List.of(50, 40, 30, 20), List.of(65, 50, 38, 25), List.of(100, 75, 55, 40), List.of(120, 100, 80, 60)),
                List.of(List.of(100, 80, 60, 45), List.of(110, 90, 70, 55), List.of(210, 160, 120, 85), List.of(240, 180, 140, 100)));

        private final String displayName;
        private final Pos finish;
        private final List<List<Integer>> objectives;
        private final List<List<Integer>> runbackObjectives;

        Course(String displayName, Pos finish, List<List<Integer>> objectives, List<List<Integer>> runbackObjectives) {
            this.displayName = displayName;
            this.finish = finish;
            this.objectives = objectives;
            this.runbackObjectives = runbackObjectives;
        }
    }
}
