package net.swofty.type.crimsonisle.dojo.tests;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.instance.block.Block;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class SwiftnessSession extends DojoSession {
    private static final int LAVA_RADIUS = 24;
    private static final int PATH_RADIUS = 20;
    private static final int POINTS_PER_BLOCK = 10;
    private static final int PHASE_TICKS = 20;
    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final Map<BlockVec, Integer> path = new HashMap<>();
    private int currentX;
    private int currentZ;

    public SwiftnessSession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.SWIFTNESS, player, arena);
    }

    @Override
    protected void build() {
        arena.fillLayer(LAVA_RADIUS, -DojoArena.LAVA_DEPTH, Block.LAVA);
        arena.set(arena.at(0, 0, 0), Block.LIME_WOOL);
    }

    @Override
    protected void onTick() {
        BlockVec current = arena.at(currentX, 0, currentZ);
        if (player.getPosition().sub(0, 0.5, 0).asBlockVec().equals(current)) {
            path.put(current, getTicks());
            if (getTicks() > 1) addPoints(POINTS_PER_BLOCK);
            placeNext(jumpDistance(getPoints()));
        }

        for (Map.Entry<BlockVec, Integer> step : List.copyOf(path.entrySet())) {
            int age = getTicks() - step.getValue();
            if (age >= PHASE_TICKS * 3) {
                path.remove(step.getKey());
                arena.set(step.getKey(), Block.AIR);
            } else if (age >= PHASE_TICKS * 2) {
                arena.set(step.getKey(), Block.RED_WOOL);
            } else if (age >= PHASE_TICKS) {
                arena.set(step.getKey(), Block.ORANGE_WOOL);
            }
        }
    }

    private void placeNext(int distance) {
        List<int[]> options = new ArrayList<>();
        for (int[] direction : DIRECTIONS) {
            int x = currentX + direction[0] * distance;
            int z = currentZ + direction[1] * distance;
            boolean inside = Math.abs(x) <= PATH_RADIUS && Math.abs(z) <= PATH_RADIUS;
            if (inside && arena.get(arena.at(x, 0, z)).air()) options.add(new int[]{x, z});
        }
        if (options.isEmpty()) {
            path.keySet().stream().filter(step -> !step.equals(arena.at(currentX, 0, currentZ))).toList()
                    .forEach(step -> {
                        path.remove(step);
                        arena.set(step, Block.AIR);
                    });
            placeNext(distance);
            return;
        }
        int[] next = options.get(ThreadLocalRandom.current().nextInt(options.size()));
        currentX = next[0];
        currentZ = next[1];
        arena.set(arena.at(currentX, 0, currentZ), Block.LIME_WOOL);
    }

    static int jumpDistance(int points) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (points >= 850) return random.nextInt(1, 4);
        return points >= 480 ? random.nextInt(1, 3) : 1;
    }
}
