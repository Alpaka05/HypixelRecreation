package net.swofty.type.skyblockgeneric.building;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.tag.Tag;
import net.swofty.type.generic.entity.hologram.ServerHolograms;
import net.swofty.type.skyblockgeneric.block.BlockType;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.placement.states.state.Facing;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;
import org.tinylog.Logger;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The portals built on a private island. Their blocks are part of the world, so the list is only stored together with it.
 */
@RequiredArgsConstructor
public final class IslandPortals {
    static final Tag<String> DESTINATION_TAG = Tag.String("travel_portal_destination");
    private static final Tag<String> ID_TAG = Tag.String("travel_portal_id");
    private static final String DATABASE_KEY = "travel_portals";
    private static final int CLEAR_WIDTH = 9;
    private static final int CLEAR_DEPTH = 5;
    private static final int CLEAR_HEIGHT = 15;

    private final SkyBlockIsland island;
    private final Map<UUID, Portal> portals = new LinkedHashMap<>();
    private final Map<UUID, ServerHolograms.ExternalHologram> holograms = new HashMap<>();

    record Portal(UUID id, PortalDestination destination, BlockVec base, boolean alongX) {
        /** Portals are designed along the x axis. */
        private BlockVec at(int x, int y, int z) {
            return alongX ? base.add(x, y, z) : base.add(z, y, x);
        }

        private Map<String, Object> serialize() {
            return Map.of("id", id.toString(), "destination", destination.name(), "x", base.blockX(), "y", base.blockY(),
                    "z", base.blockZ(), "alongX", alongX);
        }

        private static Portal deserialize(Map<?, ?> data) {
            return new Portal(UUID.fromString(String.valueOf(data.get("id"))),
                    PortalDestination.valueOf(String.valueOf(data.get("destination"))),
                    new BlockVec(((Number) data.get("x")).intValue(), ((Number) data.get("y")).intValue(),
                            ((Number) data.get("z")).intValue()), Boolean.TRUE.equals(data.get("alongX")));
        }
    }

    /** Builds the held portal facing the player and uses it up. */
    public static void place(PlayerBlockPlaceEvent event, SkyBlockPlayer player, SkyBlockItem item) {
        event.setCancelled(true);
        PortalDestination destination = PortalDestination.of(item.getItemType());
        if (destination == null || player.isGuest()) return;

        Facing facing = Facing.fromYaw(player.getPosition().yaw());
        Portal portal = new Portal(UUID.randomUUID(), destination, event.getBlockPosition().asBlockVec(),
                facing == Facing.NORTH || facing == Facing.SOUTH);
        if (!hasSpace(player, portal)) {
            player.sendMessage("<c>There isn't enough space to place this portal here!");
            return;
        }
        ItemStack held = player.getItemInMainHand();
        player.setItemInMainHand(held.withAmount(held.amount() - 1));
        player.getSkyBlockIsland().getPortals().build(portal, event.getInstance());
    }

    static boolean hasSpace(SkyBlockPlayer player, Portal portal) {
        for (int x = -CLEAR_WIDTH / 2; x <= CLEAR_WIDTH / 2; x++) {
            for (int z = -CLEAR_DEPTH / 2; z <= CLEAR_DEPTH / 2; z++) {
                for (int y = 0; y < CLEAR_HEIGHT; y++) {
                    BlockVec position = portal.at(x, y, z);
                    if (!BuildingBlocks.canEdit(player, position) || !player.getInstance().getBlock(position).air()) return false;
                }
            }
        }
        return true;
    }

    synchronized void build(Portal portal, Instance instance) {
        layout(portal).forEach((position, block) -> instance.setBlock(position,
                block.withTag(ID_TAG, portal.id().toString())));
        portals.put(portal.id(), portal);
        showHologram(portal, instance);
    }

    private static Map<BlockVec, Block> layout(Portal portal) {
        Map<BlockVec, Block> blocks = new HashMap<>();
        Block inside = new SkyBlockBlock(BlockType.TRAVEL_PORTAL).toBlock()
                .withProperty("axis", portal.alongX() ? "x" : "z").withTag(DESTINATION_TAG, portal.destination().name());
        for (int y = 0; y <= 4; y++) {
            for (int x = -1; x <= 1; x++) blocks.put(portal.at(x, y, 0), inside);
            blocks.put(portal.at(-2, y, 0), Block.POLISHED_ANDESITE);
            blocks.put(portal.at(2, y, 0), Block.POLISHED_ANDESITE);
        }
        for (int x = -2; x <= 2; x++) blocks.put(portal.at(x, 5, 0), Block.STONE);
        for (int z : List.of(-1, 1)) {
            for (int x : List.of(-3, -1, 1, 3)) blocks.put(portal.at(x, 5, z), Block.COBBLESTONE_WALL);
            for (int x = -3; x <= 3; x++) blocks.put(portal.at(x, 4, z), Block.STONE_BRICK_SLAB.withProperty("type", "top"));
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -1; z <= 1; z++) blocks.put(portal.at(x, 6, z), Block.STONE_BRICK_SLAB);
        }
        return blocks;
    }

    /** Takes a portal down without giving it back. Whatever was built in its place since then stays. */
    public void remove(UUID id) {
        remove(id, island.getIslandInstance());
    }

    synchronized void remove(UUID id, Instance instance) {
        Portal portal = portals.remove(id);
        ServerHolograms.ExternalHologram hologram = holograms.remove(id);
        if (hologram != null) ServerHolograms.removeExternalHologram(hologram);
        if (portal == null || instance == null) return;
        layout(portal).keySet().stream().filter(position -> id.toString().equals(instance.getBlock(position).getTag(ID_TAG)))
                .forEach(position -> instance.setBlock(position, Block.AIR));
    }

    public static UUID idOf(Block block) {
        return UUID.fromString(block.getTag(ID_TAG));
    }

    public static boolean isPortal(Block block) {
        return block.hasTag(ID_TAG);
    }

    private void showHologram(Portal portal, Instance instance) {
        Point center = portal.base();
        ServerHolograms.ExternalHologram hologram = ServerHolograms.ExternalHologram.builder().instance(instance)
                .pos(center.asPos().add(0.5, 1.5, 0.5))
                .text(new String[]{"<b>Travel to:", "<a>" + portal.destination().getHologramName()}).build();
        ServerHolograms.addExternalHologram(hologram);
        holograms.put(portal.id(), hologram);
    }

    public synchronized void load() {
        hideHolograms();
        portals.clear();
        if (!(island.getDatabase().get(DATABASE_KEY, List.of()) instanceof List<?> stored)) return;
        for (Object value : stored) {
            if (!(value instanceof Map<?, ?> data)) continue;
            try {
                Portal portal = Portal.deserialize(data);
                portals.put(portal.id(), portal);
                showHologram(portal, island.getIslandInstance());
            } catch (RuntimeException exception) {
                Logger.warn(exception, "[{}] Ignoring invalid portal", island.getIslandID());
            }
        }
    }

    public synchronized void save() {
        island.getDatabase().set(DATABASE_KEY, portals.values().stream().map(Portal::serialize).toList());
        hideHolograms();
    }

    private void hideHolograms() {
        holograms.values().forEach(ServerHolograms::removeExternalHologram);
        holograms.clear();
    }
}
