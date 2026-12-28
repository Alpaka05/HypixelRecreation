package net.swofty.type.crimsonisle.dojo.tests;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.block.Block;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class StaminaSession extends DojoSession {
    private static final int PLATFORM_RADIUS = 7;
    private static final int WALL_HEIGHT = 6;
    private static final int HOLE_HEIGHT = 2;
    private static final int WALL_START = 15;
    private static final int POINTS_PER_SECOND = 5;
    private static final Block WALL = Block.RED_CONCRETE;

    private final List<Wall> walls = new ArrayList<>();
    private Set<BlockVec> wallBlocks = new HashSet<>();

    public StaminaSession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.STAMINA, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.STONE_BRICKS);
        arena.set(arena.at(0, 0, 0), Block.CHISELED_STONE_BRICKS);
    }

    @Override
    protected String getDifficulty() {
        return Difficulty.of(getTicks()).displayName;
    }

    @Override
    protected void onTick() {
        if (getTicks() % TICKS_PER_SECOND == 0) addPoints(POINTS_PER_SECOND);

        Difficulty difficulty = Difficulty.of(getTicks());
        if (walls.stream().allMatch(wall -> wall.offset >= difficulty.nextWallOffset)) {
            walls.add(Wall.random(difficulty));
        }
        if (getTicks() % difficulty.ticksPerBlock == 0) {
            walls.forEach(wall -> wall.offset++);
            walls.removeIf(wall -> wall.offset > WALL_START);
            redrawWalls();
        }
        if (touchesWall(player.getPosition())) finish();
    }

    private void redrawWalls() {
        Set<BlockVec> updated = new HashSet<>();
        for (Wall wall : walls) {
            for (int across = -PLATFORM_RADIUS; across <= PLATFORM_RADIUS; across++) {
                for (int height = 1; height <= WALL_HEIGHT; height++) {
                    if (wall.isHole(across, height)) continue;
                    updated.add(wall.position(arena, across, height));
                }
            }
        }
        wallBlocks.stream().filter(block -> !updated.contains(block)).forEach(block -> arena.set(block, Block.AIR));
        updated.forEach(block -> arena.set(block, WALL));
        wallBlocks = updated;
    }

    private boolean touchesWall(Pos position) {
        double tolerance = 0.15;
        for (double x : new double[]{-tolerance, tolerance}) {
            for (double z : new double[]{-tolerance, tolerance}) {
                for (double y : new double[]{0.2, 1.5}) {
                    if (wallBlocks.contains(position.add(x, y, z).asBlockVec())) return true;
                }
            }
        }
        return false;
    }

    static final class Wall {
        private final boolean alongX;
        private final boolean reversed;
        private final int holeStart;
        private final int holeWidth;
        private int offset = -WALL_START;

        Wall(boolean alongX, boolean reversed, int holeStart, int holeWidth) {
            this.alongX = alongX;
            this.reversed = reversed;
            this.holeStart = holeStart;
            this.holeWidth = holeWidth;
        }

        private static Wall random(Difficulty difficulty) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            int holeStart = random.nextInt(-PLATFORM_RADIUS, PLATFORM_RADIUS - difficulty.holeWidth + 2);
            return new Wall(random.nextBoolean(), random.nextBoolean(), holeStart, difficulty.holeWidth);
        }

        boolean isHole(int across, int height) {
            return height <= HOLE_HEIGHT && across >= holeStart && across < holeStart + holeWidth;
        }

        private BlockVec position(DojoArena arena, int across, int height) {
            int along = reversed ? -offset : offset;
            return alongX ? arena.at(along, height, across) : arena.at(across, height, along);
        }
    }

    @RequiredArgsConstructor
    enum Difficulty {
        EASY("Easy", 0, 9, 5, 9),
        MEDIUM("Medium", 55, 7, 4, 9),
        HARD("Hard", 110, 6, 3, 5),
        INSANE("Insane", 165, 5, 2, 3);

        private final String displayName;
        private final int startsAtSecond;
        private final int ticksPerBlock;
        private final int holeWidth;
        private final int nextWallOffset;

        static Difficulty of(int ticks) {
            Difficulty reached = EASY;
            for (Difficulty difficulty : values()) {
                if (ticks >= difficulty.startsAtSecond * TICKS_PER_SECOND) reached = difficulty;
            }
            return reached;
        }
    }
}
