package net.swofty.type.skyblockgeneric.item.handlers.place;

import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.block.blocks.BlockHologram;
import net.swofty.type.skyblockgeneric.block.blocks.BlockMinionStorage;
import net.swofty.type.skyblockgeneric.building.IslandPortals;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMinionData;
import net.swofty.type.skyblockgeneric.item.components.MinionComponent;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionStorage;

import java.util.HashMap;
import java.util.Map;

public class PlaceEventRegistry {
    private static final Map<String, PlaceEventHandler> REGISTERED_HANDLERS = new HashMap<>();

    static {
        register("minion", (event, player, item) -> {
            if (!HypixelConst.isIslandServer()) {
                player.sendMessage("<c>You can only place minions on your island!");
                event.setCancelled(true);
                return;
            }

            DatapointMinionData.ProfileMinionData playerData = player.getSkyblockDataHandler().get(
                    SkyBlockDataHandler.Data.MINION_DATA, DatapointMinionData.class
            ).getValue();

            int slots = player.getMinionSlots();

            IslandMinionData minionData = player.getSkyBlockIsland().getMinionData();

            if (minionData.getMinions().size() >= slots) {
                player.sendMessage("<c>You can only place a maximum of {} minions!", slots);
                event.setCancelled(true);
                return;
            }

            MinionComponent component = item.toConfigurableItem().getComponent(MinionComponent.class);

            IslandMinionData.IslandMinion minion = minionData.initializeMinion(event.getBlockPosition().asPos(),
                    component.getMinionRegistry(),
                    item.getAttributeHandler().getMinionData(),
                    item.getAttributeHandler().isMithrilInfused());
            minionData.spawn(minion);
            BlockMinionStorage.claimAdjacentStorage(event.getInstance(), minionData, minion);

            event.setBlock(Block.AIR);

            player.sendMessage("<b>You placed a minion! ({}/{})",
                    minionData.getMinions().size(), player.getMinionSlots());
        });
        register("minion_storage", (event, player, item) -> {
            if (!HypixelConst.isIslandServer()) {
                event.setCancelled(true);
                return;
            }
            BlockMinionStorage.place(event, player,
                    MinionStorage.fromItemType(item.getAttributeHandler().getPotentialType()));
        });
        register("TRAVEL_PORTAL", IslandPortals::place);
        register("HOLOGRAM", BlockHologram::place);
        register("CARROT_CRYSTAL_PLACE", (event, player, item) -> {

        });
    }

    public static void register(String id, PlaceEventHandler handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static PlaceEventHandler getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }
}