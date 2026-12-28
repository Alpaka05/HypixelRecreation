package net.swofty.type.garden.world;

import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.generator.GenerationUnit;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;

/** Plain ground under the configured plots and NPCs, for as long as the Garden world file is not installed. */
public final class GardenPlaceholderWorld {
    private static final int GROUND_BOTTOM = 67;
    private static final int GROUND_TOP = 70;
    private static final int BARN_MIN_X = -14;
    private static final int BARN_MAX_X = 10;
    private static final int BARN_MIN_Z = -30;
    private static final int BARN_MAX_Z = -13;

    private GardenPlaceholderWorld() {
    }

    public static void generate(GenerationUnit unit, WorldBuildLimits limits) {
        Point start = unit.absoluteStart();
        if (start.x() < limits.minX() || start.x() > limits.maxX() || start.z() < limits.minZ() || start.z() > limits.maxZ()) return;

        unit.modifier().fillHeight(GROUND_BOTTOM, GROUND_TOP, Block.DIRT);
        unit.modifier().fillHeight(GROUND_TOP, GROUND_TOP + 1, Block.GRASS_BLOCK);
        Point end = unit.absoluteEnd();
        for (int x = Math.max(BARN_MIN_X, start.blockX()); x <= Math.min(BARN_MAX_X, end.blockX() - 1); x++) {
            for (int z = Math.max(BARN_MIN_Z, start.blockZ()); z <= Math.min(BARN_MAX_Z, end.blockZ() - 1); z++) {
                unit.modifier().setBlock(x, GROUND_TOP + 1, z, Block.OAK_PLANKS);
            }
        }
    }
}
