package net.swofty.type.dungeon.run;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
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
    /** Damage needed per class milestone on Floor I. */
    private static final long[] MILESTONES = {60_000, 300_000, 1_200_000, 3_000_000, 6_000_000, 9_000_000, 12_000_000, 15_000_000, 18_000_000};

    private final DungeonPlayer player;
    private DungeonClassType dungeonClass = DungeonClassType.BERSERK;
    private boolean ready;
    private int reviveAtTick;
    private double damage;
    private boolean chestClaimed;
    private final Map<CatacombsRewardChest, List<FloorOneLoot.Reward>> chests = new EnumMap<>(CatacombsRewardChest.class);

    public int milestone() {
        int milestone = 0;
        while (milestone < MILESTONES.length && damage >= MILESTONES[milestone]) milestone++;
        return milestone;
    }

    public static long milestoneDamage(int milestone) {
        return MILESTONES[milestone - 1];
    }
}
