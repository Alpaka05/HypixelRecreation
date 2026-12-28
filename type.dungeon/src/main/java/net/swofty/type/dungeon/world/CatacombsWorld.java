package net.swofty.type.dungeon.world;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.instance.block.Block;
import net.swofty.dungeons.DungeonRoomType;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Cell;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Door;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * The blocks of one floor. Rooms sit on Hypixel's grid (north-west corner -200/-200, one cell every 32 blocks,
 * 3x4 doorways centred between cells), which client mods rely on. The room interiors are plain shells because
 * no Catacombs room schematics exist in this repository.
 */
public final class CatacombsWorld {
    public static final int ORIGIN = -200;
    public static final int CELL = 32;
    public static final int FLOOR_Y = 68;
    private static final int CEILING_Y = 84;
    private static final int ROOM = 31;
    private static final int MIDDLE = 15;
    private static final int DOOR_HEIGHT = 4;

    private static final int ARENA_MIN_X = -66;
    private static final int ARENA_MIN_Z = -34;
    private static final int ARENA_SIZE = 45;
    private static final int ARENA_CEILING_Y = 94;
    public static final Pos ARENA_CENTER = new Pos(ARENA_MIN_X + ARENA_SIZE / 2 + 0.5, FLOOR_Y + 1, ARENA_MIN_Z + ARENA_SIZE / 2 + 0.5);
    public static final Pos ARENA_ENTRY = ARENA_CENTER.add(0, 0, ARENA_SIZE / 2.0 - 4).withYaw(180);

    private final CatacombsFloorPlan plan;
    private final Room[][] cells;
    private final InstanceContainer container;
    private final SharedInstance instance;

    public CatacombsWorld(CatacombsFloorPlan plan) {
        this.plan = plan;
        this.cells = new Room[plan.width()][plan.height()];
        plan.rooms().forEach(room -> room.cells().forEach(cell -> cells[cell.x()][cell.y()] = room));

        var manager = MinecraftServer.getInstanceManager();
        container = manager.createInstanceContainer(
                MinecraftServer.getDimensionTypeRegistry().getKey(Key.key("skyblock:island")));
        container.setGenerator(unit -> {
            Point start = unit.absoluteStart();
            Point end = unit.absoluteEnd();
            for (int x = start.blockX(); x < end.blockX(); x++) {
                for (int z = start.blockZ(); z < end.blockZ(); z++) {
                    for (int y = Math.max(FLOOR_Y, start.blockY()); y < Math.min(ARENA_CEILING_Y + 1, end.blockY()); y++) {
                        Block block = blockAt(x, y, z);
                        if (!block.air()) unit.modifier().setBlock(x, y, z, block);
                    }
                }
            }
        });
        instance = manager.createSharedInstance(container);
    }

    public SharedInstance instance() {
        return instance;
    }

    public void unregister() {
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        MinecraftServer.getInstanceManager().unregisterInstance(container);
    }

    public CompletableFuture<Void> load(boolean arena) {
        List<CompletableFuture<?>> chunks = new ArrayList<>();
        loadArea(chunks, ORIGIN, ORIGIN, plan.width() * CELL, plan.height() * CELL);
        if (arena) loadArea(chunks, ARENA_MIN_X, ARENA_MIN_Z, ARENA_SIZE, ARENA_SIZE);
        return CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new));
    }

    private void loadArea(List<CompletableFuture<?>> chunks, int minX, int minZ, int sizeX, int sizeZ) {
        for (int x = minX >> 4; x <= (minX + sizeX) >> 4; x++) {
            for (int z = minZ >> 4; z <= (minZ + sizeZ) >> 4; z++) {
                chunks.add(instance.loadChunk(x, z));
            }
        }
    }

    public @Nullable Room roomAt(Point position) {
        return room(Math.floorDiv(position.blockX() - ORIGIN, CELL), Math.floorDiv(position.blockZ() - ORIGIN, CELL));
    }

    private @Nullable Room room(int x, int y) {
        return x < 0 || y < 0 || x >= plan.width() || y >= plan.height() ? null : cells[x][y];
    }

    public static boolean inArena(Point position) {
        return position.x() >= ARENA_MIN_X && position.z() >= ARENA_MIN_Z;
    }

    /** Position inside a cell, counted from its north-west corner. */
    public static Pos inCell(Cell cell, double x, double y, double z) {
        return new Pos(ORIGIN + cell.x() * CELL + x, y, ORIGIN + cell.y() * CELL + z);
    }

    public static Pos center(Room room) {
        return inCell(room.cells().getFirst(), MIDDLE + 0.5, FLOOR_Y + 1, MIDDLE + 0.5);
    }

    public static Pos randomFloor(Room room, Random random) {
        Cell cell = room.cells().get(random.nextInt(room.cells().size()));
        int x;
        int z;
        do {
            x = random.nextInt(4, ROOM - 4);
            z = random.nextInt(4, ROOM - 4);
        } while (pillar(x, z));
        return inCell(cell, x + 0.5, FLOOR_Y + 1, z + 0.5);
    }

    public static boolean isDoorBlock(Door door, Point position) {
        Pos center = doorCenter(door);
        int dx = Math.abs(position.blockX() - center.blockX());
        int dz = Math.abs(position.blockZ() - center.blockZ());
        return dx <= 1 && dz <= 1 && position.blockY() > FLOOR_Y && position.blockY() <= FLOOR_Y + DOOR_HEIGHT;
    }

    private static Pos doorCenter(Door door) {
        Pos from = inCell(door.from(), MIDDLE, FLOOR_Y + 1, MIDDLE);
        Pos to = inCell(door.to(), MIDDLE, FLOOR_Y + 1, MIDDLE);
        return from.add(to).div(2);
    }

    public void open(Door door) {
        Pos center = doorCenter(door);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 0; y < DOOR_HEIGHT; y++) {
                    instance.setBlock(center.add(x, y, z), Block.AIR);
                }
            }
        }
    }

    public Block blockAt(int x, int y, int z) {
        if (x >= ARENA_MIN_X && x < ARENA_MIN_X + ARENA_SIZE && z >= ARENA_MIN_Z && z < ARENA_MIN_Z + ARENA_SIZE) {
            return arenaBlock(x - ARENA_MIN_X, y, z - ARENA_MIN_Z);
        }
        int cellX = Math.floorDiv(x - ORIGIN, CELL);
        int cellY = Math.floorDiv(z - ORIGIN, CELL);
        Room room = room(cellX, cellY);
        if (room == null || y < FLOOR_Y || y > CEILING_Y) return Block.AIR;
        if (y == FLOOR_Y) return floorBlock(room.type());
        if (y == CEILING_Y) return Block.STONE_BRICKS;

        BlockVec position = new BlockVec(x, y, z);
        for (Door door : plan.doors()) {
            if (!isDoorBlock(door, position)) continue;
            return switch (door.type()) {
                case NORMAL -> Block.AIR;
                case ENTRANCE -> Block.INFESTED_CHISELED_STONE_BRICKS;
                case WITHER -> Block.COAL_BLOCK;
                case BLOOD -> Block.RED_TERRACOTTA;
            };
        }

        int localX = Math.floorMod(x - ORIGIN, CELL);
        int localZ = Math.floorMod(z - ORIGIN, CELL);
        if (open(room, cellX, cellY, localX, localZ)) {
            return room.type() == DungeonRoomType.BASE && pillar(localX, localZ) ? Block.POLISHED_ANDESITE : Block.AIR;
        }
        return y == FLOOR_Y + 5 ? Block.CHISELED_STONE_BRICKS : Block.STONE_BRICKS;
    }

    /** Interior of a room, including the strip between two cells that belong to the same room. */
    private boolean open(Room room, int cellX, int cellY, int localX, int localZ) {
        boolean insideX = localX > 0 && localX < ROOM - 1;
        boolean insideZ = localZ > 0 && localZ < ROOM - 1;
        if (insideX && insideZ) return true;
        if (insideZ) return room(localX == 0 ? cellX - 1 : cellX + 1, cellY) == room;
        if (insideX) return room(cellX, localZ == 0 ? cellY - 1 : cellY + 1) == room;
        return false;
    }

    private static boolean pillar(int localX, int localZ) {
        return (localX == 8 || localX == 22) && (localZ == 8 || localZ == 22);
    }

    private static Block floorBlock(DungeonRoomType type) {
        return switch (type) {
            case ENTRANCE -> Block.MOSSY_STONE_BRICKS;
            case FAIRY -> Block.PINK_TERRACOTTA;
            case PUZZLE -> Block.PURPLE_TERRACOTTA;
            case MINI_BOSS -> Block.YELLOW_TERRACOTTA;
            case TRAP -> Block.ORANGE_TERRACOTTA;
            case BLOOD, EXIT -> Block.RED_NETHER_BRICKS;
            case BASE -> Block.STONE;
        };
    }

    private static Block arenaBlock(int localX, int y, int localZ) {
        if (y < FLOOR_Y || y > ARENA_CEILING_Y) return Block.AIR;
        if (y == FLOOR_Y) return (localX / 4 + localZ / 4) % 2 == 0 ? Block.RED_CONCRETE : Block.YELLOW_CONCRETE;
        boolean wall = localX == 0 || localZ == 0 || localX == ARENA_SIZE - 1 || localZ == ARENA_SIZE - 1;
        if (wall || y == ARENA_CEILING_Y) return Block.STONE_BRICKS;
        int fromCenterX = Math.abs(localX - ARENA_SIZE / 2);
        int fromCenterZ = Math.abs(localZ - ARENA_SIZE / 2);
        boolean column = fromCenterX >= 10 && fromCenterX <= 12 && fromCenterZ >= 10 && fromCenterZ <= 12;
        return column ? Block.QUARTZ_BLOCK : Block.AIR;
    }
}
