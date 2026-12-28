package net.swofty.type.skyblockgeneric.event.actions.player;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.BlockChangePacket;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** The ice only exists on the clients, so it is never saved with an island and never blocks a fishing bobber. */
public class ActionFrostWalker implements HypixelEventClass {
    private static final int MELT_SECONDS = 3;

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerMoveEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (!event.isOnGround() || event.getNewPosition().sameBlock(player.getPosition())) return;
        List<Integer> levels = player.getEnchantmentHandler().getArmorLevels(EnchantmentType.FROST_WALKER);
        if (levels.isEmpty()) return;

        Instance instance = player.getInstance();
        BlockVec below = event.getNewPosition().sub(0, 1, 0).asBlockVec();
        int radius = levels.getFirst();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                BlockVec position = below.add(x, 0, z).asBlockVec();
                if (instance.isChunkLoaded(position) && isWaterSurface(instance, position)) freeze(instance, position);
            }
        }
    }

    private static boolean isWaterSurface(Instance instance, BlockVec position) {
        return instance.getBlock(position).compare(Block.WATER, Block.Comparator.STATE)
                && instance.getBlock(position.add(0, 1, 0)).air();
    }

    private static void freeze(Instance instance, BlockVec position) {
        instance.sendGroupedPacket(new BlockChangePacket(position, Block.FROSTED_ICE));
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (instance.isChunkLoaded(position)) {
                instance.sendGroupedPacket(new BlockChangePacket(position, instance.getBlock(position)));
            }
        }, TaskSchedule.seconds(MELT_SECONDS), TaskSchedule.stop());
    }
}
