package net.swofty.type.dungeonhub.race;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.race.RaceManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DungeonHubRaces {
    private static final List<ItemType> TALISMANS = List.of(
            ItemType.CAT_TALISMAN, ItemType.LYNX_TALISMAN, ItemType.CHEETAH_TALISMAN);
    private static final List<RaceManager> RACES = createRaces();
    private static final Map<UUID, RaceManager> SELECTED = new ConcurrentHashMap<>();

    private DungeonHubRaces() {
    }

    private static List<RaceManager> createRaces() {
        List<RaceManager> races = new ArrayList<>();
        for (DungeonHubRace.Course course : DungeonHubRace.Course.values()) {
            for (DungeonHubRace.Setting setting : DungeonHubRace.Setting.values()) {
                races.add(new RaceManager(new DungeonHubRace(course, setting, false)));
                races.add(new RaceManager(new DungeonHubRace(course, setting, true)));
            }
        }
        return List.copyOf(races);
    }

    public static @Nullable RaceManager selected(SkyBlockPlayer player) {
        return SELECTED.get(player.getUuid());
    }

    public static void forget(UUID player) {
        SELECTED.remove(player);
    }

    static RaceManager get(DungeonHubRace.Course course, DungeonHubRace.Setting setting, boolean runback) {
        return RACES.get((course.ordinal() * DungeonHubRace.Setting.values().length + setting.ordinal()) * 2 + (runback ? 1 : 0));
    }

    static void select(SkyBlockPlayer player, RaceManager race) {
        RaceManager previous = SELECTED.put(player.getUuid(), race);
        if (previous != null) previous.cancelRace(player);
        race.updateForPlayer(HypixelConst.getInstanceContainer(), player);
    }

    /** The talisman for the number of courses on which every objective of a setting is beaten. */
    public static @Nullable ItemType earnedTalisman(SkyBlockPlayer player) {
        long courses = RACES.stream().map(manager -> (DungeonHubRace) manager.getRace())
                .filter(race -> race.isCompleted(player)).map(DungeonHubRace::getCourse).distinct().count();
        return courses == 0 ? null : TALISMANS.get((int) courses - 1);
    }

    public static List<ItemType> talismansBelow(ItemType talisman) {
        return TALISMANS.subList(0, TALISMANS.indexOf(talisman));
    }
}
