package net.swofty.type.dungeon.run;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.FloorOneLoot;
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
    private final CatacombsMode mode;
    private DungeonClassType dungeonClass = DungeonClassType.BERSERK;
    private boolean ready;
    private int reviveAtTick;
    private double damage;
    private boolean chestClaimed;
    private final Map<CatacombsRewardChest, List<FloorOneLoot.Reward>> chests = new EnumMap<>(CatacombsRewardChest.class);

    public int milestone() {
        int milestone = 0;
        while (milestone < MILESTONES.length && damage >= milestoneDamage(milestone + 1)) milestone++;
        return milestone;
    }

    /** The damage on Floor I. */
    public long milestoneDamage(int milestone) {
        return MILESTONES[milestone - 1] * (mode == CatacombsMode.MASTER ? 850_000L : 60_000L);
    }
}
