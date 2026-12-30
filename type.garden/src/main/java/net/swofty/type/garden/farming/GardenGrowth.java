package net.swofty.type.garden.farming;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.instance.palette.Palette;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Vanilla's random ticks for the crops of every Garden someone is on. The Crop Growth of the profile speeds them up. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GardenGrowth {
    private static final int RANDOM_TICKS_PER_SECTION = 3;
    private static final int COLUMN_HEIGHT = 3;
    private static final int WATER_RADIUS = 4;
    private static final double DRY_FARMLAND_MULTIPLIER = 0.6;
    private static final List<BlockFace> SIDES = List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
    private static final IntSet TICKING_STATES = tickingStates();

    private static IntSet tickingStates() {
        IntSet states = new IntOpenHashSet();
        for (GardenCrop crop : GardenCrop.values()) {
            crop.getBlock().possibleStates().stream().filter(state -> !crop.isRipe(state)).forEach(state -> states.add(state.stateId()));
        }
        Block.FARMLAND.possibleStates().forEach(state -> states.add(state.stateId()));
        return states;
    }

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            SkyBlockGarden.getLoadedGardens().forEach(GardenGrowth::tick);
            return TaskSchedule.nextTick();
        }, ExecutionType.TICK_END);
    }

    private static void tick(SkyBlockGarden garden) {
        Instance instance = garden.getGardenInstance();
        if (instance == null || instance.getPlayers().isEmpty()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) instance.getPlayers().iterator().next();
        if (player.getSkyblockDataHandler() == null) return;
        double multiplier = 1 + GardenServices.levels().getCropGrowth(GardenGuiSupport.core(player), GardenGuiSupport.greenhouse(player)) / 100D;
        for (Chunk chunk : instance.getChunks()) {
            if (!chunk.getViewers().isEmpty()) tick(instance, chunk, multiplier);
        }
    }

    private static void tick(Instance instance, Chunk chunk, double multiplier) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int section = chunk.getMinSection(); section < chunk.getMaxSection(); section++) {
            Palette blocks = chunk.getSection(section).blockPalette();
            if (blocks.isEmpty()) continue;
            for (int i = 0; i < RANDOM_TICKS_PER_SECTION; i++) {
                int x = random.nextInt(16);
                int y = random.nextInt(16);
                int z = random.nextInt(16);
                if (!TICKING_STATES.contains(blocks.get(x, y, z))) continue;
                Point position = new BlockVec(chunk.getChunkX() * 16 + x, section * 16 + y, chunk.getChunkZ() * 16 + z);
                randomTick(instance, position, multiplier);
            }
        }
    }

    static void randomTick(Instance instance, Point position, double multiplier) {
        Block block = instance.getBlock(position);
        if (block.compare(Block.FARMLAND)) {
            Block wet = block.withProperty("moisture", isNearWater(instance, position) ? "7" : "0");
            if (!wet.equals(block)) instance.setBlock(position, wet);
            return;
        }
        GardenCrop crop = GardenCrop.byBlock(block);
        if (crop == null) return;
        Block soil = instance.getBlock(position.sub(0, 1, 0));
        boolean dry = soil.compare(Block.FARMLAND) && "0".equals(soil.getProperty("moisture"));
        double chance = crop.getGrowthChance() * multiplier * (dry ? DRY_FARMLAND_MULTIPLIER : 1);
        if (ThreadLocalRandom.current().nextDouble() < chance) grow(instance, position, block, crop);
    }

    static void grow(Instance instance, Point position, Block block, GardenCrop crop) {
        switch (crop.getKind()) {
            case AGED -> age(instance, position, block, crop);
            case STEM -> {
                if (GardenCrop.age(block) < crop.getMaximumAge()) age(instance, position, block, crop);
                else bearFruit(instance, position, crop);
            }
            case COLUMN -> {
                Point top = position;
                while (instance.getBlock(top.add(0, 1, 0)).compare(crop.getBlock())) top = top.add(0, 1, 0);
                Point bottom = position;
                while (instance.getBlock(bottom.sub(0, 1, 0)).compare(crop.getBlock())) bottom = bottom.sub(0, 1, 0);
                Point free = top.add(0, 1, 0);
                if (free.blockY() - bottom.blockY() < COLUMN_HEIGHT && instance.getBlock(free).air()) {
                    instance.setBlock(free, crop.getBlock());
                }
            }
            case SPREADING -> {
                Point target = position.relative(randomSide());
                if (instance.getBlock(target).air() && crop.growsOn(instance.getBlock(target.sub(0, 1, 0)))) {
                    instance.setBlock(target, crop.getBlock());
                }
            }
            case FLOWER -> bloom(instance, position, crop);
        }
    }

    private static void age(Instance instance, Point position, Block block, GardenCrop crop) {
        int age = GardenCrop.age(block);
        if (age < crop.getMaximumAge()) instance.setBlock(position, block.withProperty("age", String.valueOf(age + 1)));
    }

    private static void bearFruit(Instance instance, Point position, GardenCrop crop) {
        Block fruit = crop.fruit();
        if (SIDES.stream().anyMatch(side -> instance.getBlock(position.relative(side)).compare(fruit))) return;
        Point target = position.relative(randomSide());
        Block ground = instance.getBlock(target.sub(0, 1, 0));
        boolean fertile = ground.compare(Block.FARMLAND) || ground.compare(Block.DIRT) || ground.compare(Block.GRASS_BLOCK)
                || ground.compare(Block.COARSE_DIRT) || ground.compare(Block.PODZOL);
        if (fertile && instance.getBlock(target).air()) instance.setBlock(target, fruit);
    }

    private static void bloom(Instance instance, Point position, GardenCrop crop) {
        Point above = position.add(0, 1, 0);
        if (isLowerHalf(instance.getBlock(position)) && instance.getBlock(above).air()) {
            instance.setBlock(above, crop.getBlock().withProperty("half", "upper"));
        }
    }

    static boolean isLowerHalf(Block block) {
        return "lower".equals(block.getProperty("half"));
    }

    private static BlockFace randomSide() {
        return SIDES.get(ThreadLocalRandom.current().nextInt(SIDES.size()));
    }

    static boolean isNearWater(Instance instance, Point farmland) {
        for (int y = 0; y <= 1; y++) {
            for (int x = -WATER_RADIUS; x <= WATER_RADIUS; x++) {
                for (int z = -WATER_RADIUS; z <= WATER_RADIUS; z++) {
                    Point position = farmland.add(x, y, z);
                    if (instance.isChunkLoaded(position) && instance.getBlock(position).compare(Block.WATER)) return true;
                }
            }
        }
        return false;
    }
}
