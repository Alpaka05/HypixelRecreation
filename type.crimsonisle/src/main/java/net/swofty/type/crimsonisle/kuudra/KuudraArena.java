package net.swofty.type.crimsonisle.kuudra;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Kuudra's Hollow, built in code because no world of it exists. Heights, the supply piles, the places where crates
 * land, Elle's bridge, the tentacles, the pods and the lair below sit at Hypixel's coordinates, which client mods rely on.
 */
public final class KuudraArena {
    public static final Pos CENTER = new Pos(-101.5, 79, -105.5);
    public static final Pos ELLE = new Pos(-101.5, 79, -175.5);
    public static final Pos ENTRY = new Pos(-101.5, 79, -168.5, 180, 0);
    public static final Pos BODY = new Pos(-101.5, 66, -40.5, 180, 0);
    public static final Pos PERK_SHOP = new Pos(-101.5, 79, -124.5);
    public static final Pos CONSUMPTION_ZONE = new Pos(-101.5, 77, -65.5);
    public static final double CONSUMPTION_RADIUS = 3.5;
    public static final double LAVA_SURFACE = 75;

    public static final Pos STOMACH = new Pos(-160.5, 27, -163.5);
    public static final List<Pos> PODS = List.of(new Pos(-154.5, 29, -156.5), new Pos(-152.5, 27, -172.5), new Pos(-167.5, 28, -167.5));

    public static final Pos LAIR = new Pos(-101.5, 6, -105.5);
    /** A player this high above the lair gets caught by the Wandering Blazes around its top. */
    public static final double LAIR_CEILING = 30;
    /** The four sides of the lair on which Kuudra surfaces. */
    public static final List<Pos> LAIR_SIDES = List.of(new Pos(-131.5, 0, -105.5), new Pos(-71.5, 0, -105.5),
            new Pos(-101.5, 0, -75.5), new Pos(-101.5, 0, -135.5));

    public static final List<Pos> SUPPLY_PILES = List.of(new Pos(-106, 79, -113), new Pos(-110, 79, -106),
            new Pos(-98, 79, -99), new Pos(-106, 79, -99), new Pos(-94, 79, -106), new Pos(-98, 79, -113));
    /** Directions, seen from the center, in which crates float towards the platform. */
    public static final List<Pos> CRATE_SPOTS = List.of(new Pos(-81, 75, -143), new Pos(-65.5, 75, -87.5),
            new Pos(-113.5, 75, -68.5), new Pos(-67.5, 75, -122.5), new Pos(-142.5, 75, -151), new Pos(-143, 75, -125),
            new Pos(-143, 75, -80));
    public static final List<Pos> CANNONS = List.of(new Pos(-81.5, 79, -92.5), new Pos(-121.5, 79, -92.5),
            new Pos(-81.5, 79, -118.5), new Pos(-121.5, 79, -118.5));
    public static final List<Pos> ISLANDS = List.of(new Pos(-81.5, 93, -85.5), new Pos(-121.5, 93, -85.5),
            new Pos(-81.5, 93, -125.5), new Pos(-121.5, 93, -125.5));
    public static final List<Pos> TENTACLES = List.of(new Pos(-144, 67, -139), new Pos(-146, 67, -125.5),
            new Pos(-155.5, 67, -94.5), new Pos(-145, 67, -74), new Pos(-51, 67, -84.5), new Pos(-54, 67, -131.5),
            new Pos(-68.5, 67, -149), new Pos(-91.5, 67, -159), new Pos(-120, 67, -157), new Pos(-155.5, 67, -116.5),
            new Pos(-129, 67, -59), new Pos(-66, 67, -65), new Pos(-46.5, 67, -107.5));

    static final int PLATFORM_RADIUS = 44;
    private static final int LAIR_RADIUS = 20;
    private static final int STOMACH_RADIUS = 18;
    private static final int ISLAND_RADIUS = 4;
    private static final int MIN = -192;
    private static final int MAX = -16;
    private static final int BRIDGE_END = -182;
    private static final int LAVA_TOP = 74;
    private static final int BED = 72;

    private final InstanceContainer instance;

    public KuudraArena() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer(
                MinecraftServer.getDimensionTypeRegistry().getKey(Key.key("skyblock:island")));
        instance.setGenerator(unit -> {
            Point start = unit.absoluteStart();
            Point end = unit.absoluteEnd();
            if (start.y() > ISLANDS.getFirst().y() || end.y() <= 0) return;
            for (int x = start.blockX(); x < end.blockX(); x++) {
                for (int z = start.blockZ(); z < end.blockZ(); z++) {
                    for (int y = Math.max(0, start.blockY()); y < Math.min(ISLANDS.getFirst().blockY(), end.blockY()); y++) {
                        Block block = blockAt(x, y, z);
                        if (!block.air()) unit.modifier().setBlock(x, y, z, block);
                    }
                }
            }
        });
    }

    public InstanceContainer instance() {
        return instance;
    }

    public CompletableFuture<Void> load() {
        List<CompletableFuture<?>> chunks = new ArrayList<>();
        for (int x = MIN >> 4; x < MAX >> 4; x++) {
            for (int z = MIN >> 4; z < MAX >> 4; z++) chunks.add(instance.loadChunk(x, z));
        }
        return CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new)).thenRun(() -> {
            CANNONS.forEach(cannon -> instance.setBlock(cannon, Block.POLISHED_BLACKSTONE));
            instance.setBlock(PERK_SHOP, Block.ENDER_CHEST);
        });
    }

    /** The bridge from Elle's place to the platform. */
    public void collapseBridge() {
        for (int x = -105; x <= -99; x++) {
            for (int z = BRIDGE_END; z < CENTER.blockZ() - PLATFORM_RADIUS + 1; z++) {
                if (bridge(x, z)) instance.setBlock(x, 78, z, Block.AIR);
            }
        }
    }

    public static boolean onBridge(Pos position) {
        return position.y() > LAVA_SURFACE && position.z() < CENTER.z() - PLATFORM_RADIUS;
    }

    public static double fromCenter(Point position) {
        return Math.hypot(position.x() - CENTER.x(), position.z() - CENTER.z());
    }

    /** The point {@code distance} blocks away from the center in the direction of {@code spot}. */
    public static Pos towards(Pos spot, double distance) {
        double factor = distance / fromCenter(spot);
        return new Pos(CENTER.x() + (spot.x() - CENTER.x()) * factor, spot.y(), CENTER.z() + (spot.z() - CENTER.z()) * factor);
    }

    static double platformTop(double fromCenter) {
        return fromCenter <= 26 ? 79 : fromCenter <= 36 ? 78 : 77;
    }

    static Block blockAt(int x, int y, int z) {
        double fromCenter = Math.hypot(x + 0.5 - CENTER.x(), z + 0.5 - CENTER.z());
        if (y >= BED) return hollowBlock(x, y, z, fromCenter);

        double fromStomach = Math.sqrt(Math.pow(x + 0.5 - STOMACH.x(), 2) + Math.pow(y + 0.5 - STOMACH.y(), 2)
                + Math.pow(z + 0.5 - STOMACH.z(), 2));
        if (fromStomach <= STOMACH_RADIUS) {
            return fromStomach > STOMACH_RADIUS - 2 || y < STOMACH.y() ? Block.NETHER_WART_BLOCK : podBlock(x, y, z);
        }
        if (y == 1) return Block.BLACKSTONE;
        if (y > 1 && y < LAIR.y() && fromCenter <= LAIR_RADIUS) return Block.CRYING_OBSIDIAN;
        return y == 2 || y == 3 ? Block.LAVA : Block.AIR;
    }

    private static Block hollowBlock(int x, int y, int z, double fromCenter) {
        if (y == BED) return Block.BLACKSTONE;
        if (fromCenter <= PLATFORM_RADIUS && y < platformTop(fromCenter)) {
            if (y < platformTop(fromCenter) - 1) return Block.BLACKSTONE;
            boolean consumption = Math.hypot(x + 0.5 - CONSUMPTION_ZONE.x(), z + 0.5 - CONSUMPTION_ZONE.z()) <= CONSUMPTION_RADIUS;
            return consumption ? Block.CRIMSON_NYLIUM : Block.POLISHED_BLACKSTONE_BRICKS;
        }
        if (y == 78 && bridge(x, z)) return Block.NETHER_BRICKS;
        if (y <= LAVA_TOP) return Block.LAVA;
        if (y < ISLANDS.getFirst().y() - 2) return Block.AIR;
        boolean island = ISLANDS.stream().anyMatch(spot -> Math.hypot(x + 0.5 - spot.x(), z + 0.5 - spot.z()) <= ISLAND_RADIUS);
        return island ? Block.NETHERRACK : Block.AIR;
    }

    private static boolean bridge(int x, int z) {
        double fromCenter = Math.hypot(x + 0.5 - CENTER.x(), z + 0.5 - CENTER.z());
        return Math.abs(x + 0.5 - CENTER.x()) <= 3.5 && z >= BRIDGE_END && z < CENTER.z() && fromCenter > PLATFORM_RADIUS;
    }

    private static Block podBlock(int x, int y, int z) {
        return podAt(new Pos(x + 0.5, y, z + 0.5)) < 0 ? Block.AIR : Block.PURPLE_STAINED_GLASS;
    }

    /** The index of the pod which the block belongs to, or -1. */
    public static int podAt(Point block) {
        for (int index = 0; index < PODS.size(); index++) {
            Pos pod = PODS.get(index);
            if (Math.abs(block.blockX() - pod.blockX()) <= 1 && Math.abs(block.blockZ() - pod.blockZ()) <= 1
                    && Math.abs(block.blockY() - pod.blockY()) <= 1) return index;
        }
        return -1;
    }

    public void unregister() {
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }
}
