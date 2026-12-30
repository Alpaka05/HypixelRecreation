package net.swofty.dungeons.catacombs.mob;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;

import java.util.List;
import java.util.Map;

/** Per-floor monster stats for the floors that can be played. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatacombsMobStats {
    public record Stats(String id, String displayName, int level, long health, long damage, int defense,
                        int combatXp, int coins, int xpOrbs) {}

    public record FloorMobs(List<Stats> roomMobs, List<Stats> minibosses, Stats bloodMob, int bloodMobCount) {
        public FloorMobs {
            roomMobs = List.copyOf(roomMobs);
            minibosses = List.copyOf(minibosses);
        }
    }

    public record BonzoStats(Stats boss, long projectileDamage, Stats undead) {}

    private static final BonzoStats BONZO = new BonzoStats(
            new Stats("BONZO", "Bonzo", 221, 250_000, 2_664, 0, 1_657, 552, 663), 1_598,
            new Stats("BONZO_SUMMON_UNDEAD", "Undead", 99, 50_000, 1_440, 0, 0, 0, 0));
    private static final BonzoStats MASTER_BONZO = new BonzoStats(
            new Stats("BONZO", "Bonzo", 221, 200_000_000, 350_000, 0, 1_657, 552, 663), 350_000,
            new Stats("BONZO_SUMMON_UNDEAD", "Undead", 99, 15_000_000, 40_000, 0, 0, 0, 0));

    private static final Stats WATCHER_BONZO = new Stats("WATCHER_BONZO", "Bonzo", 3, 295_000, 3_200, 0, 200, 1, 30);
    private static final Stats MASTER_WATCHER_BONZO =
            new Stats("WATCHER_BONZO", "Bonzo", 3, 45_000_000, 60_000, 0, 300, 1, 30);

    public record ScarfStats(Stats boss, Stats warrior, Stats priest, Stats mage, Stats archer) {}

    private static final ScarfStats SCARF = new ScarfStats(
            new Stats("SCARF", "Scarf", 1, 1_000_000, 3_840, 0, 0, 0, 0),
            new Stats("UNDEAD_WARRIOR", "Undead Warrior", 1, 500_000, 3_600, 0, 125, 1, 100),
            new Stats("UNDEAD_PRIEST", "Undead Priest", 1, 600_000, 2_400, 0, 125, 1, 100),
            new Stats("UNDEAD_MAGE", "Undead Mage", 1, 400_000, 3_040, 0, 125, 1, 100),
            new Stats("UNDEAD_ARCHER", "Undead Archer", 1, 400_000, 3_040, 0, 125, 1, 100));
    private static final ScarfStats MASTER_SCARF = new ScarfStats(
            new Stats("SCARF", "Scarf", 1, 375_000_000, 90_000, 0, 0, 0, 0),
            new Stats("UNDEAD_WARRIOR", "Undead Warrior", 1, 75_000_000, 67_500, 0, 188, 1, 100),
            new Stats("UNDEAD_PRIEST", "Undead Priest", 1, 90_000_000, 45_000, 0, 188, 1, 100),
            new Stats("UNDEAD_MAGE", "Undead Mage", 1, 60_000_000, 57_000, 0, 188, 1, 100),
            new Stats("UNDEAD_ARCHER", "Undead Archer", 1, 60_000_000, 64_500, 0, 188, 1, 100));

    public record ProfessorStats(Stats boss, Stats healthy, Stats reinforced, Stats chaos, Stats laser,
                                 Stats rogue, Stats elderRogue) {}

    private static final ProfessorStats PROFESSOR = new ProfessorStats(
            new Stats("PROFESSOR", "The Professor", 1, 3_000_000, 6_640, 0, 0, 0, 0),
            new Stats("HEALTHY_GUARDIAN", "Healthy Guardian", 1, 1_000_000, 4_480, 0, 150, 1, 100),
            new Stats("REINFORCED_GUARDIAN", "Reinforced Guardian", 1, 1_200_000, 5_600, 0, 150, 1, 100),
            new Stats("CHAOS_GUARDIAN", "Chaos Guardian", 1, 1_000_000, 3_200, 0, 150, 1, 100),
            new Stats("LASER_GUARDIAN", "Laser Guardian", 1, 1_000_000, 4_800, 0, 150, 1, 100),
            new Stats("ROGUE_GUARDIAN", "Rogue Guardian", 1, 100_000, 2_640, 0, 100, 1, 100),
            new Stats("ELDER_ROGUE_GUARDIAN", "Elder Rogue Guardian", 1, 200_000, 4_800, 0, 100, 1, 100));
    private static final ProfessorStats MASTER_PROFESSOR = new ProfessorStats(
            new Stats("PROFESSOR", "The Professor", 1, 600_000_000, 150_000, 0, 0, 0, 0),
            new Stats("HEALTHY_GUARDIAN", "Healthy Guardian", 1, 120_000_000, 90_000, 0, 225, 1, 100),
            new Stats("REINFORCED_GUARDIAN", "Reinforced Guardian", 1, 140_000_000, 90_000, 0, 225, 1, 100),
            new Stats("CHAOS_GUARDIAN", "Chaos Guardian", 1, 120_000_000, 60_000, 0, 225, 1, 100),
            new Stats("LASER_GUARDIAN", "Laser Guardian", 1, 120_000_000, 60_000, 0, 225, 1, 100),
            new Stats("ROGUE_GUARDIAN", "Rogue Guardian", 1, 20_000_000, 50_000, 0, 150, 1, 100),
            new Stats("ELDER_ROGUE_GUARDIAN", "Elder Rogue Guardian", 1, 50_000_000, 62_000, 0, 150, 1, 100));

    private static final Map<CatacombsFloor, FloorMobs> NORMAL_FLOORS = Map.of(
            CatacombsFloor.ENTRANCE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 40, 7_000, 201, 0, 60, 13, 44),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 49, 14_000, 226, 0, 73, 16, 53),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 47, 9_000, 291, 0, 70, 15, 51),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 54, 14_000, 327, 0, 81, 18, 59)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 96, 40_000, 226, 100, 720, 240, 288)),
                    new Stats("WATCHER_UNDEAD", "Undead", 90, 14_000, 1_440, 0, 0, 0, 0), 9),
            CatacombsFloor.FLOOR_ONE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 58, 24_000, 244, 0, 87, 19, 63),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 52, 16_000, 244, 0, 78, 17, 57),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 55, 12_800, 368, 0, 82, 18, 60),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 63, 25_600, 342, 0, 94, 21, 69)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 103, 52_000, 244, 100, 720, 240, 288)),
                    new Stats("WATCHER_UNDEAD", "Undead", 90, 14_000, 1_440, 0, 0, 0, 0), 10),
            CatacombsFloor.FLOOR_TWO, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 70, 54_000, 832, 0, 48, 1, 30),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 70, 34_000, 840, 0, 48, 1, 30),
                    new Stats("SKELETON_SOLDIER", "Skeleton Soldier", 76, 52_000, 1_120, 0, 50, 1, 30),
                    new Stats("SKELETON_MASTER", "Skeleton Master", 78, 52_000, 2_625, 0, 52, 1, 30),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 71, 23_000, 1_200, 0, 48, 1, 30),
                    new Stats("CRYPT_SOULEATER", "Crypt Souleater", 75, 48_000, 1_120, 0, 50, 1, 30),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 77, 65_000, 1_120, 0, 69, 1, 30)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 91, 130_000, 856, 100, 110, 1, 125),
                            new Stats("ANGRY_ARCHAEOLOGIST", "Angry Archaeologist", 100, 35_000, 1_152, 1_000, 110, 1, 130)),
                    new Stats("WATCHER_UNDEAD", "Undead", 3, 32_000, 2_600, 1_000, 125, 1, 100), 11),
            CatacombsFloor.FLOOR_THREE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_SOLDIER", "Zombie Soldier", 83, 140_000, 1_640, 0, 52, 1, 30),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 80, 62_000, 1_600, 0, 52, 1, 30),
                    new Stats("SKELETON_SOLDIER", "Skeleton Soldier", 86, 90_000, 1_920, 0, 54, 1, 30),
                    new Stats("SKELETON_MASTER", "Skeleton Master", 88, 99_000, 4_050, 0, 56, 1, 30),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 81, 40_000, 1_800, 0, 52, 1, 30),
                    new Stats("CRYPT_SOULEATER", "Crypt Souleater", 85, 85_000, 2_000, 0, 54, 1, 30),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 87, 118_000, 1_880, 0, 73, 1, 30)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 101, 250_000, 1_760, 100, 115, 1, 140),
                            new Stats("ANGRY_ARCHAEOLOGIST", "Angry Archaeologist", 110, 60_000, 2_280, 1_050, 115, 1, 145),
                            new Stats("SHADOW_ASSASSIN", "Shadow Assassin", 120, 700_000, 2_300, 0, 115, 1, 100)),
                    new Stats("WATCHER_UNDEAD", "Undead", 4, 41_000, 2_880, 1_350, 150, 1, 30), 12));

    private static final Map<CatacombsFloor, FloorMobs> MASTER_FLOORS = Map.of(
            CatacombsFloor.FLOOR_ONE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 60, 1_600_000, 14_000, 0, 87, 19, 63),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 60, 1_300_000, 16_000, 0, 78, 17, 57),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 61, 850_000, 15_000, 0, 82, 18, 60),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 67, 1_050_000, 16_000, 0, 94, 21, 69)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 85, 8_000_000, 24_000, 100, 720, 240, 288)),
                    new Stats("WATCHER_UNDEAD", "Undead", 90, 800_000, 54_000, 0, 0, 0, 0), 10),
            CatacombsFloor.FLOOR_TWO, new FloorMobs(List.of(
                    new Stats("ZOMBIE_GRUNT", "Zombie Grunt", 70, 3_000_000, 24_000, 0, 72, 1, 90),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 70, 2_400_000, 27_000, 0, 72, 1, 30),
                    new Stats("SKELETON_SOLDIER", "Skeleton Soldier", 76, 3_000_000, 30_000, 0, 75, 1, 30),
                    new Stats("SKELETON_MASTER", "Skeleton Master", 78, 3_450_000, 45_000, 0, 78, 1, 30),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 71, 1_500_000, 24_750, 0, 72, 1, 50),
                    new Stats("CRYPT_SOULEATER", "Crypt Souleater", 75, 2_100_000, 26_250, 0, 75, 1, 50),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 77, 2_025_000, 27_750, 0, 104, 1, 50)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 90, 14_250_000, 42_000, 100, 165, 1, 125),
                            new Stats("ANGRY_ARCHAEOLOGIST", "Angry Archaeologist", 100, 1_875_000, 40_500, 1_000, 165, 1, 130)),
                    new Stats("WATCHER_UNDEAD", "Undead", 3, 900_000, 63_000, 1_600, 188, 1, 100), 11),
            CatacombsFloor.FLOOR_THREE, new FloorMobs(List.of(
                    new Stats("ZOMBIE_SOLDIER", "Zombie Soldier", 83, 6_000_000, 44_000, 0, 78, 1, 110),
                    new Stats("SKELETON_GRUNT", "Skeleton Grunt", 80, 6_000_000, 60_000, 0, 78, 1, 30),
                    new Stats("SKELETON_SOLDIER", "Skeleton Soldier", 86, 7_200_000, 67_500, 0, 81, 1, 30),
                    new Stats("SKELETON_MASTER", "Skeleton Master", 88, 5_400_000, 75_000, 0, 84, 1, 30),
                    new Stats("CRYPT_LURKER", "Crypt Lurker", 81, 2_300_000, 36_000, 0, 78, 1, 50),
                    new Stats("CRYPT_SOULEATER", "Crypt Souleater", 85, 5_100_000, 60_000, 0, 81, 1, 50),
                    new Stats("CRYPT_DREADLORD", "Crypt Dreadlord", 87, 3_300_000, 42_000, 0, 110, 1, 50)),
                    List.of(new Stats("LOST_ADVENTURER", "Lost Adventurer", 101, 24_000_000, 70_000, 100, 173, 1, 280),
                            new Stats("ANGRY_ARCHAEOLOGIST", "Angry Archaeologist", 110, 3_000_000, 64_000, 1_050, 173, 1, 145),
                            new Stats("SHADOW_ASSASSIN", "Shadow Assassin", 120, 40_000_000, 84_000, 0, 173, 1, 100)),
                    new Stats("WATCHER_UNDEAD", "Undead", 4, 1_000_000, 72_000, 1_600, 225, 1, 30), 12));

    public static boolean playable(CatacombsFloor floor, CatacombsMode mode) {
        return floors(mode).containsKey(floor);
    }

    public static FloorMobs floor(CatacombsFloor floor, CatacombsMode mode) {
        FloorMobs mobs = floors(mode).get(floor);
        if (mobs == null) throw new IllegalArgumentException(mode + " " + floor.displayName() + " is not playable yet");
        return mobs;
    }

    public static BonzoStats bonzo(CatacombsMode mode) {
        return mode == CatacombsMode.MASTER ? MASTER_BONZO : BONZO;
    }

    /** The Bonzo the Watcher raises on Floor III. */
    public static Stats watcherBonzo(CatacombsMode mode) {
        return mode == CatacombsMode.MASTER ? MASTER_WATCHER_BONZO : WATCHER_BONZO;
    }

    public static ScarfStats scarf(CatacombsMode mode) {
        return mode == CatacombsMode.MASTER ? MASTER_SCARF : SCARF;
    }

    public static ProfessorStats professor(CatacombsMode mode) {
        return mode == CatacombsMode.MASTER ? MASTER_PROFESSOR : PROFESSOR;
    }

    private static Map<CatacombsFloor, FloorMobs> floors(CatacombsMode mode) {
        return mode == CatacombsMode.MASTER ? MASTER_FLOORS : NORMAL_FLOORS;
    }
}
