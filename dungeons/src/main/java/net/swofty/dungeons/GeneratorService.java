package net.swofty.dungeons;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
public class GeneratorService {
    private static final int MAX_ATTEMPTS = 10_000;

    private final DungeonsData data;
    @Getter
    private GenerationStage currentStage = GenerationStage.INITIALIZATION;
    @Getter
    private long generationStartTime;

    public CompletableFuture<CatacombsDungeon> generate() {
        generationStartTime = System.currentTimeMillis();
        CompletableFuture<CatacombsDungeon> future = new CompletableFuture<>();
        Thread.startVirtualThread(() -> {
            try {
                future.complete(generate(new Random()));
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future;
    }

    /** A random layout can turn out unusable (no legal fairy room, blocked path, too few dead ends); those are rerolled. */
    public CatacombsDungeon generate(Random random) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            CatacombsDungeon dungeon = attempt(random);
            if (dungeon != null) return dungeon;
        }
        throw new IllegalStateException("No valid " + data.getWidth() + "x" + data.getHeight() + " dungeon layout found");
    }

    private CatacombsDungeon attempt(Random random) {
        currentStage = GenerationStage.INITIALIZATION;
        int width = data.getWidth();
        int height = data.getHeight();
        int entranceX = random.nextInt(width);
        int exitX = random.nextInt(width);

        List<int[]> inner = new ArrayList<>();
        for (int x = 1; x < width - 1; x++) {
            for (int y = 1; y < height - 1; y++) {
                inner.add(new int[]{x, y});
            }
        }
        List<int[]> fairyCandidates = inner.stream()
                .filter(cell -> !touches(cell, entranceX, 0) && !touches(cell, exitX, height - 1))
                .toList();
        if (fairyCandidates.isEmpty()) return null;
        int[] fairy = fairyCandidates.get(random.nextInt(fairyCandidates.size()));
        int[] beforeFairy = inner.get(random.nextInt(inner.size()));
        if (beforeFairy[0] == fairy[0] && beforeFairy[1] == fairy[1]) return null;

        CatacombsDungeon dungeon = new CatacombsDungeon();
        DungeonUtilities.loopOverDungeonRooms(data).forEach(cell ->
                dungeon.setRoom(cell.getKey(), cell.getValue(), CatacombsDungeon.DungeonRoom.ofBase()));
        dungeon.setRoom(entranceX, 0, new CatacombsDungeon.DungeonRoom(DungeonRoomType.ENTRANCE));
        dungeon.setRoom(exitX, height - 1, new CatacombsDungeon.DungeonRoom(DungeonRoomType.EXIT));
        dungeon.setRoom(fairy[0], fairy[1], new CatacombsDungeon.DungeonRoom(DungeonRoomType.FAIRY));

        currentStage = GenerationStage.CRITICAL_PATH;
        List<int[]> path = new ArrayList<>();
        int[][] waypoints = {{entranceX, 0}, beforeFairy, fairy, {exitX, height - 1}};
        for (int stage = 1; stage < waypoints.length; stage++) {
            int[] from = waypoints[stage - 1];
            int[] to = waypoints[stage];
            List<int[]> blocked = new ArrayList<>(path);
            // Later waypoints and the exit may not be crossed early.
            for (int later = stage + 1; later < waypoints.length; later++) blocked.add(waypoints[later]);
            List<int[]> segment = DungeonUtilities.aStar(blocked, from[0], from[1], to[0], to[1], width, height);
            if (segment.size() < 2) return null;
            if (stage > 1) path.removeLast();
            for (int[] cell : segment) path.add(new int[]{cell[0], cell[1], stage});
        }
        for (int index = 0; index < path.size(); index++) {
            int[] cell = path.get(index);
            CatacombsDungeon.DungeonRoom room = dungeon.getRoom(cell[0], cell[1]);
            room.setCritical(true);
            room.setStage(cell[2]);
            if (index > 0) dungeon.connectRooms(path.get(index - 1)[0], path.get(index - 1)[1], cell[0], cell[1]);
        }

        currentStage = GenerationStage.SIDE_PATHS;
        if (!growSidePaths(dungeon, path)) return null;

        currentStage = GenerationStage.ROOM_ASSIGNMENT;
        if (!assignRooms(dungeon, random)) return null;
        for (int stage = 1; stage <= 3; stage++) {
            int current = stage;
            // Every stage has to hold a room whose monsters can drop the key to the next one.
            if (dungeon.getRooms().values().stream().noneMatch(room ->
                    room.getRoomType() == DungeonRoomType.BASE && room.getStage() == current)) return null;
        }

        currentStage = GenerationStage.CORRIDOR_ASSIGNMENT;
        assignCorridors(dungeon, random);

        currentStage = GenerationStage.FINAL_TOUCHES;
        connectNeighbours(dungeon, random);
        return dungeon;
    }

    private static boolean touches(int[] cell, int x, int y) {
        return Math.abs(cell[0] - x) <= 1 && Math.abs(cell[1] - y) <= 1;
    }

    /** Fills the grid from the critical path outwards; earlier stages get to expand first. */
    private boolean growSidePaths(CatacombsDungeon dungeon, List<int[]> path) {
        List<int[]> rooms = new ArrayList<>(path.subList(1, path.size() - 1));
        int filled = path.size();
        int total = data.getWidth() * data.getHeight();
        for (int cycle = 1; filled < total; cycle++) {
            List<int[]> added = new ArrayList<>();
            for (int[] cell : rooms) {
                if (cell[2] > cycle) continue;
                for (int[] neighbour : DungeonUtilities.getFreeNeighbours(cell[0], cell[1], dungeon, data)) {
                    dungeon.connectRooms(cell[0], cell[1], neighbour[0], neighbour[1]);
                    dungeon.getRoom(neighbour[0], neighbour[1]).setStage(cell[2]);
                    added.add(new int[]{neighbour[0], neighbour[1], cell[2]});
                }
            }
            if (added.isEmpty() && cycle >= 3) return false;
            filled += added.size();
            rooms.addAll(added);
        }
        return true;
    }

    /** Special rooms only go into dead ends off the critical path, so they never block progress. */
    private boolean assignRooms(CatacombsDungeon dungeon, Random random) {
        List<CatacombsDungeon.DungeonRoom> deadEnds = new ArrayList<>();
        DungeonUtilities.loopOverDungeonRooms(data).forEach(cell -> {
            CatacombsDungeon.DungeonRoom room = dungeon.getRoom(cell.getKey(), cell.getValue());
            if (room.getRoomType() == DungeonRoomType.BASE && !room.isCritical()
                    && dungeon.getDoors(cell.getKey(), cell.getValue()).size() == 1) deadEnds.add(room);
        });
        Collections.shuffle(deadEnds, random);

        Map<DungeonRoomType, Integer> amounts = new HashMap<>();
        for (DungeonRoomType type : DungeonRoomType.values()) {
            DungeonsData.RoomData roomData = data.getDataForOrNull(type);
            if (roomData == null || !type.isAutomaticallyPlace()) continue;
            amounts.put(type, random.nextInt(roomData.minimumAmount(), roomData.maximumAmount() + 1));
        }
        if (amounts.values().stream().mapToInt(Integer::intValue).sum() > deadEnds.size()) return false;
        amounts.forEach((type, amount) -> {
            for (int index = 0; index < amount; index++) deadEnds.removeLast().setRoomType(type);
        });
        return true;
    }

    private void connectNeighbours(CatacombsDungeon dungeon, Random random) {
        DungeonUtilities.loopOverDungeonRooms(data).forEach(cell -> {
            int x = cell.getKey();
            int y = cell.getValue();
            CatacombsDungeon.DungeonRoom room = dungeon.getRoom(x, y);
            if (room.getRoomType() != DungeonRoomType.BASE) return;
            for (int[] adjacent : DungeonUtilities.getAdjacentBaseRooms(x, y, dungeon, data)) {
                if (dungeon.getRoom(adjacent[0], adjacent[1]).getStage() != room.getStage()) continue;
                if (dungeon.isConnected(x, y, adjacent[0], adjacent[1])) continue;
                if (random.nextBoolean()) dungeon.connectRooms(x, y, adjacent[0], adjacent[1]);
            }
        });
    }

    private void assignCorridors(CatacombsDungeon dungeon, Random random) {
        int corridorID = 1;
        boolean[][] visited = new boolean[data.getWidth()][data.getHeight()]; // Track visited rooms

        for (int y = 0; y < data.getHeight(); y++) {
            for (int x = 0; x < data.getWidth(); x++) {
                CatacombsDungeon.DungeonRoom initialRoom = dungeon.getRoom(x, y);
                if (!visited[x][y] && initialRoom.getRoomType() == DungeonRoomType.BASE) {
                    List<int[]> potentialCorridorSet = new ArrayList<>();
                    Queue<int[]> queue = new LinkedList<>();
                    queue.offer(new int[]{x, y});
                    int currentStage = initialRoom.getStage(); // Ensure same stage for corridor consistency

                    while (!queue.isEmpty() && potentialCorridorSet.size() < 3) {
                        int[] current = queue.poll();
                        int curX = current[0], curY = current[1];

                        if (visited[curX][curY]) continue;
                        visited[curX][curY] = true;

                        CatacombsDungeon.DungeonRoom currentRoom = dungeon.getRoom(curX, curY);
                        if (currentRoom.getRoomType() == DungeonRoomType.BASE && currentRoom.getStage() == currentStage) {
                            potentialCorridorSet.add(current);

                            // Check adjacent base rooms of the same stage for potential inclusion
                            List<int[]> adjacents = DungeonUtilities.getAdjacentBaseRooms(curX, curY, dungeon, data);
                            for (int[] adj : adjacents) {
                                CatacombsDungeon.DungeonRoom adjRoom = dungeon.getRoom(adj[0], adj[1]);
                                if (!visited[adj[0]][adj[1]] && adjRoom.getStage() == currentStage && random.nextBoolean()) {
                                    queue.offer(adj);
                                }
                            }
                        }
                    }

                    // Validate and assign corridor ID only if the set connects two or more rooms
                    if (potentialCorridorSet.size() > 1) {
                        for (int[] coords : potentialCorridorSet) {
                            CatacombsDungeon.DungeonRoom room = dungeon.getRoom(coords[0], coords[1]);
                            room.setCorridorNumber(corridorID); // Assign corridor ID
                            dungeon.setRoom(coords[0], coords[1], room);
                        }
                        corridorID++; // Increment corridor ID for the next valid set
                    }
                }
            }
        }
    }

    public enum GenerationStage {
        INITIALIZATION,
        CRITICAL_PATH,
        SIDE_PATHS,
        ROOM_ASSIGNMENT,
        CORRIDOR_ASSIGNMENT,
        FINAL_TOUCHES
    }
}
