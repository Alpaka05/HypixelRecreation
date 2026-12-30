package net.swofty.dungeons.catacombs.generation;

import net.swofty.dungeons.CatacombsDungeon;
import net.swofty.dungeons.DungeonRoomType;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.puzzle.CatacombsPuzzle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * The playable reading of a generated grid: corridor cells merged into rooms, and the doors between them.
 * The critical path changes stage twice, which is where the wither doors sit; the last door is the blood door.
 */
public record CatacombsFloorPlan(int width, int height, List<Room> rooms, List<Door> doors) {
    public CatacombsFloorPlan {
        rooms = List.copyOf(rooms);
        doors = List.copyOf(doors);
    }

    public record Cell(int x, int y) {}

    public record Room(int id, DungeonRoomType type, int stage, List<Cell> cells, CatacombsPuzzle puzzle) {
        public Room {
            cells = List.copyOf(cells);
        }
    }

    public record Door(int id, Cell from, Cell to, DoorType type) {}

    public enum DoorType {
        ENTRANCE,
        NORMAL,
        WITHER,
        BLOOD
    }

    public Room roomAt(Cell cell) {
        return rooms.stream().filter(room -> room.cells().contains(cell)).findFirst().orElse(null);
    }

    public Room room(DungeonRoomType type) {
        return rooms.stream().filter(room -> room.type() == type).findFirst().orElseThrow();
    }

    /** The only door of a special room, seen from inside: {@code from} is the room's own cell. */
    public Door doorOf(Room room) {
        Cell cell = room.cells().getFirst();
        Door door = doors.stream().filter(candidate -> candidate.from().equals(cell) || candidate.to().equals(cell))
                .findFirst().orElseThrow();
        return door.from().equals(cell) ? door : new Door(door.id(), cell, door.from(), door.type());
    }

    /** Rooms whose monsters may carry the key for the locked door that ends {@code stage}. */
    public List<Room> keyRooms(int stage) {
        return rooms.stream()
                .filter(room -> room.type() == DungeonRoomType.BASE && room.stage() == stage)
                .toList();
    }

    /** Every room that can be entered while all wither and blood doors after {@code stage} are still shut. */
    public Set<Room> reachable(int stage) {
        Set<Room> visited = new HashSet<>();
        Deque<Room> queue = new ArrayDeque<>(List.of(room(DungeonRoomType.ENTRANCE)));
        while (!queue.isEmpty()) {
            Room room = queue.poll();
            if (!visited.add(room)) continue;
            for (Door door : doors) {
                Room from = roomAt(door.from());
                Room to = roomAt(door.to());
                if (from != room && to != room) continue;
                Room other = from == room ? to : from;
                boolean locked = door.type() == DoorType.BLOOD || door.type() == DoorType.WITHER;
                if (locked && Math.min(from.stage(), to.stage()) >= stage) continue;
                queue.add(other);
            }
        }
        return visited;
    }

    public static CatacombsFloorPlan of(CatacombsDungeon dungeon, CatacombsFloorDefinition floor,
                                        Collection<CatacombsPuzzle> playablePuzzles, RandomGenerator random) {
        List<CatacombsPuzzle> puzzles = new ArrayList<>(playablePuzzles.stream()
                .filter(floor.possiblePuzzles()::contains).sorted().toList());
        Collections.shuffle(puzzles, java.util.Random.from(random));

        Map<Cell, Integer> roomIds = new HashMap<>();
        List<Room> rooms = new ArrayList<>();
        int width = floor.floor().dungeonSize().width();
        int height = floor.floor().dungeonSize().height();
        int puzzleIndex = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell start = new Cell(x, y);
                if (roomIds.containsKey(start)) continue;
                CatacombsDungeon.DungeonRoom source = dungeon.getRoom(x, y);
                List<Cell> cells = collect(dungeon, start);
                CatacombsPuzzle puzzle = null;
                if (source.getRoomType() == DungeonRoomType.PUZZLE) {
                    if (puzzles.isEmpty()) throw new IllegalStateException("No playable puzzle for " + floor.floor());
                    puzzle = puzzles.get(puzzleIndex++ % puzzles.size());
                }
                DungeonRoomType type = source.getRoomType() == DungeonRoomType.EXIT
                        ? DungeonRoomType.BLOOD : source.getRoomType();
                int id = rooms.size();
                cells.forEach(cell -> roomIds.put(cell, id));
                rooms.add(new Room(id, type, source.getStage(), cells, puzzle));
            }
        }

        List<Door> doors = new ArrayList<>();
        Set<Set<Cell>> placed = new HashSet<>();
        for (CatacombsDungeon.DungeonDoor connection : dungeon.getDoorConnections()) {
            Cell from = new Cell(connection.x1(), connection.y1());
            Cell to = new Cell(connection.x2(), connection.y2());
            Room fromRoom = rooms.get(roomIds.get(from));
            Room toRoom = rooms.get(roomIds.get(to));
            if (fromRoom == toRoom || !placed.add(Set.of(from, to))) continue;
            doors.add(new Door(doors.size(), from, to, doorType(fromRoom, toRoom)));
        }
        return new CatacombsFloorPlan(width, height, rooms, doors);
    }

    private static DoorType doorType(Room from, Room to) {
        if (from.type() == DungeonRoomType.BLOOD || to.type() == DungeonRoomType.BLOOD) return DoorType.BLOOD;
        if (from.type() == DungeonRoomType.ENTRANCE || to.type() == DungeonRoomType.ENTRANCE) return DoorType.ENTRANCE;
        return from.stage() == to.stage() ? DoorType.NORMAL : DoorType.WITHER;
    }

    private static List<Cell> collect(CatacombsDungeon dungeon, Cell start) {
        int corridor = dungeon.getRoom(start.x(), start.y()).getCorridorNumber();
        if (corridor == 0) return List.of(start);
        List<Cell> cells = new ArrayList<>();
        dungeon.getRooms().forEach((position, room) -> {
            if (room.getCorridorNumber() == corridor) cells.add(new Cell(position.getKey(), position.getValue()));
        });
        cells.sort(java.util.Comparator.comparingInt(Cell::y).thenComparingInt(Cell::x));
        return cells;
    }
}
