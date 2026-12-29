package net.swofty.type.skyblockgeneric.dungeon;

import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;

import java.util.UUID;

public record DungeonRun(UUID id, CatacombsFloor floor, CatacombsMode mode, long startedAt) {
    public long minutes() {
        return (System.currentTimeMillis() - startedAt) / 60_000;
    }
}
