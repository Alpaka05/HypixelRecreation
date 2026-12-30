package net.swofty.type.dungeon.run;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.CatacombsLoot;
import net.swofty.type.dungeon.user.DungeonPlayer;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** One player's part in a run. */
@Getter
@Setter
@RequiredArgsConstructor
public class DungeonMember {
    /** How much more damage each class milestone needs than the first one. */
    private static final int[] MILESTONES = {1, 5, 20, 50, 100, 150, 200, 250, 300};

    private final DungeonPlayer player;
    private final CatacombsFloorDefinition floor;
    private DungeonClassType dungeonClass = DungeonClassType.BERSERK;
    private boolean ready;
    private int reviveAtTick;
    /** Whether a Revive Stone is bringing this ghost back. */
    private boolean reviving;
    private double damage;
    private boolean chestClaimed;
    private final Map<CatacombsRewardChest, List<CatacombsLoot.Reward>> chests = new EnumMap<>(CatacombsRewardChest.class);

    public int milestone() {
        int milestone = 0;
        while (milestone < MILESTONES.length && damage >= milestoneDamage(milestone + 1)) milestone++;
        return milestone;
    }

    public long milestoneDamage(int milestone) {
        boolean master = floor.mode() == CatacombsMode.MASTER;
        long first = switch (floor.floor()) {
            case FLOOR_TWO -> master ? 950_000 : 100_000;
            case FLOOR_THREE -> master ? 1_050_000 : 150_000;
            default -> master ? 850_000 : 60_000;
        };
        return MILESTONES[milestone - 1] * first;
    }
}
