package net.swofty.dungeons.catacombs.mob;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.dungeons.catacombs.CatacombsFloor;

import java.util.List;
import java.util.Map;

/** Per-floor monster stats for the floors that can be played. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatacombsMobStats {
    public record Stats(String id, String displayName, int level, long health, long damage, int defense,
                        int combatXp, int coins, int xpOrbs) {}

    public record FloorMobs(List<Stats> roomMobs, Stats miniboss, Stats bloodMob, int bloodMobCount) {
        public FloorMobs {
            roomMobs = List.copyOf(roomMobs);
        }
    }

    public static final Stats BONZO = new Stats("BONZO", "Bonzo", 221, 250_000, 2_664, 0, 1_657, 552, 663);
    public static final long BONZO_PROJECTILE_DAMAGE = 1_598;
    public static final Stats BONZO_UNDEAD = new Stats("BONZO_SUMMON_UNDEAD", "Undead", 99, 50_000, 1_440, 0, 0, 0, 0);

    private static final Map<CatacombsFloor, FloorMobs> FLOORS = Map.of(
            CatacombsFloor.ENTRANCE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 40, 7_000, 201, 0, 60, 13, 44),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 49, 14_000, 226, 0, 73, 16, 53),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 47, 9_000, 291, 0, 70, 15, 51),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 54, 14_000, 327, 0, 81, 18, 59)),
                    new Stats("LOST_ADVENTURER", "Lost Adventurer", 96, 40_000, 226, 100, 720, 240, 288),
                    new Stats("WATCHER_UNDEAD", "Undead", 90, 14_000, 1_440, 0, 0, 0, 0), 9),
            CatacombsFloor.FLOOR_ONE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 58, 24_000, 244, 0, 87, 19, 63),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 52, 16_000, 244, 0, 78, 17, 57),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 55, 12_800, 368, 0, 82, 18, 60),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 63, 25_600, 342, 0, 94, 21, 69)),
                    new Stats("LOST_ADVENTURER", "Lost Adventurer", 103, 52_000, 244, 100, 720, 240, 288),
                    new Stats("WATCHER_UNDEAD", "Undead", 90, 14_000, 1_440, 0, 0, 0, 0), 10));

    public static boolean playable(CatacombsFloor floor) {
        return FLOORS.containsKey(floor);
    }

    public static FloorMobs floor(CatacombsFloor floor) {
        FloorMobs mobs = FLOORS.get(floor);
        if (mobs == null) throw new IllegalArgumentException(floor.displayName() + " is not playable yet");
        return mobs;
    }
}
