package net.swofty.type.skyblockgeneric.building;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.instance.block.Block;
import net.minestom.server.tag.Tag;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.warps.TravelScrollType;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/** Where the portals made with a Portalizer lead to. */
@Getter
@RequiredArgsConstructor
public enum PortalDestination {
    HUB_CASTLE(TravelScrollType.HUB_CASTLE, ItemType.HUB_CASTLE_PORTAL, ServerType.SKYBLOCK_HUB, true, "Hub Castle"),
    MUSEUM(TravelScrollType.HUB_MUSEUM, ItemType.MUSEUM_PORTAL, ServerType.SKYBLOCK_HUB, true, "Museum"),
    DARK_AUCTION(TravelScrollType.HUB_DARK_AUCTION, ItemType.DARK_AUCTION_PORTAL, ServerType.SKYBLOCK_HUB, true, "Dark Auction Shack"),
    HUB_CRYPTS(TravelScrollType.HUB_CRYPTS, ItemType.HUB_CRYPTS_PORTAL, ServerType.SKYBLOCK_HUB, true, "Hub Crypts"),
    BIRCH_PARK(TravelScrollType.THE_PARK, ItemType.FORAGING_1_PORTAL, ServerType.SKYBLOCK_THE_PARK, false, "Birch Park"),
    BACKWATER_BAYOU(TravelScrollType.BAYOU, ItemType.FISHING_1_PORTAL, ServerType.SKYBLOCK_BACKWATER_BAYOU, false, "Backwater Bayou");

    private static final long TRAVEL_COOLDOWN_MILLIS = 5_000;
    private static final Tag<Long> TRAVELLED_AT = Tag.Transient("travel_portal_used_at");

    private final TravelScrollType scroll;
    private final ItemType portalItem;
    private final ServerType serverType;
    /** False if the island's own spawn is the destination. */
    private final boolean exactLocation;
    private final String hologramName;

    public static @Nullable PortalDestination of(TravelScrollType scroll) {
        return Arrays.stream(values()).filter(destination -> destination.scroll == scroll).findFirst().orElse(null);
    }

    public static @Nullable PortalDestination of(ItemType portalItem) {
        return Arrays.stream(values()).filter(destination -> destination.portalItem == portalItem).findFirst().orElse(null);
    }

    public static @Nullable PortalDestination of(Block block) {
        String name = block.getTag(IslandPortals.DESTINATION_TAG);
        return name == null ? null : valueOf(name);
    }

    public void send(SkyBlockPlayer player) {
        Long travelledAt = player.getTag(TRAVELLED_AT);
        long now = System.currentTimeMillis();
        if (travelledAt != null && now - travelledAt < TRAVEL_COOLDOWN_MILLIS) return;
        player.setTag(TRAVELLED_AT, now);

        ProxyPlayer proxyPlayer = player.asProxyPlayer();
        proxyPlayer.transferToWithIndication(serverType).thenRun(() -> {
            if (exactLocation) proxyPlayer.teleport(scroll.getLocation());
        });
    }
}
