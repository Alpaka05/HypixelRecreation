package net.swofty.type.jerrysworkshop.treasure;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/** Items frozen into the ice of the Glacial Cave, each only there for one player. */
public final class FrozenTreasures {
    private static final int SECONDS_BETWEEN_TREASURES = 10;
    private static final int MAXIMUM_NEW = 4;
    private static final int REACH = 12;
    private static final int ATTEMPTS = 200;

    private static final Map<UUID, Map<BlockVec, Treasure>> TREASURES = new ConcurrentHashMap<>();

    private static final List<Loot> LOOT = List.of(
            new Loot(ItemType.GLACIAL_TALISMAN, 1, 1, 10),
            new Loot(ItemType.GLACIAL_FRAGMENT, 1, 1, 180),
            new Loot(ItemType.ENCHANTED_PACKED_ICE, 1, 1, 10),
            new Loot(ItemType.ENCHANTED_ICE, 1, 16, 100),
            new Loot(ItemType.PACKED_ICE, 32, 32, 300),
            new Loot(ItemType.ICE_BAIT, 16, 16, 600),
            new Loot(ItemType.WHITE_GIFT, 1, 1, 1_561));

    private FrozenTreasures() {
    }

    public static void start() {
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            ScheduleUtility.runIsolated("frozen treasures", FrozenTreasures::freezeNew);
            return TaskSchedule.seconds(SECONDS_BETWEEN_TREASURES);
        }, ExecutionType.TICK_END);
    }

    private static void freezeNew() {
        List<SkyBlockPlayer> players = SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(player -> isInCave(player.getPosition())).toList();
        TREASURES.keySet().removeIf(owner -> {
            if (players.stream().anyMatch(player -> player.getUuid().equals(owner))) return false;
            TREASURES.get(owner).values().forEach(treasure -> treasure.display().remove());
            return true;
        });
        for (SkyBlockPlayer player : players) {
            int amount = ThreadLocalRandom.current().nextInt(1, MAXIMUM_NEW + 1);
            for (int i = 0; i < amount; i++) freeze(player);
        }
    }

    private static void freeze(SkyBlockPlayer player) {
        Map<BlockVec, Treasure> treasures = TREASURES.computeIfAbsent(player.getUuid(), _ -> new HashMap<>());
        BlockVec ice = findIce(player.getInstance(), player.getPosition());
        if (ice == null || treasures.containsKey(ice)) return;

        Loot loot = roll(ThreadLocalRandom.current().nextInt(totalWeight()));
        Entity display = new Entity(EntityType.ITEM_DISPLAY);
        display.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setHasNoGravity(true);
            meta.setItemStack(new SkyBlockItem(loot.item()).getItemStack());
        });
        display.updateViewableRule(viewer -> viewer.getUuid().equals(player.getUuid()));
        display.setInstance(player.getInstance(), ice.add(0.5, 0.5, 0.5));
        treasures.put(ice, new Treasure(loot, display));
    }

    private static BlockVec findIce(Instance instance, Pos around) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockVec position = around.add(random.nextInt(-REACH, REACH + 1), random.nextInt(-REACH / 2, REACH / 2 + 1),
                    random.nextInt(-REACH, REACH + 1)).asBlockVec();
            if (!instance.isChunkLoaded(position) || !instance.getBlock(position).compare(Block.ICE)
                    || !isInCave(position.asPos())) continue;
            for (BlockFace face : BlockFace.values()) {
                BlockVec neighbour = position.relative(face).asBlockVec();
                if (instance.isChunkLoaded(neighbour) && instance.getBlock(neighbour).air()) return position;
            }
        }
        return null;
    }

    private static boolean isInCave(Pos position) {
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(position);
        return region != null && region.getType() == RegionType.GLACIAL_CAVE;
    }

    public static void collect(SkyBlockPlayer player, Point position) {
        Map<BlockVec, Treasure> treasures = TREASURES.get(player.getUuid());
        Treasure treasure = treasures == null ? null : treasures.remove(position.asBlockVec());
        if (treasure == null) return;
        treasure.display().remove();

        Loot loot = treasure.loot();
        SkyBlockItem item = new SkyBlockItem(loot.item(),
                ThreadLocalRandom.current().nextInt(loot.minimum(), loot.maximum() + 1));
        player.sendMessage("<3><l>FROZEN TREASURE! </l><b>You found {}<b>!", loot.item().getDisplayName());
        player.giveLoot(item, item.getAmount(), position.asPos());
    }

    static int totalWeight() {
        return LOOT.stream().mapToInt(Loot::weight).sum();
    }

    static Loot roll(int value) {
        for (Loot loot : LOOT) {
            value -= loot.weight();
            if (value < 0) return loot;
        }
        throw new IllegalArgumentException("Roll exceeds the total weight");
    }

    record Loot(ItemType item, int minimum, int maximum, int weight) {
    }

    private record Treasure(Loot loot, Entity display) {
    }
}
