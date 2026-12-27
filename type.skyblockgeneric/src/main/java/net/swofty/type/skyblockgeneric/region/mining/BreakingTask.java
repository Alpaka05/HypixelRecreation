package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.network.packet.client.play.ClientPlayerActionPacket;
import net.minestom.server.network.packet.server.play.BlockBreakAnimationPacket;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.event.custom.PlayerDamageSkyBlockBlockEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class BreakingTask {
    private static final double COMPLETE = 1 - 1e-9;

    private double progress = 0;
    private final PrecisionTarget precisionTarget;
    private final SkyBlockPlayer player;
    private final PositionedBlock block;
    private final double breakTime;
    private TaskSchedule nextSchedule;
    private final int sequence;

    public BreakingTask(SkyBlockPlayer player, PositionedBlock block, SkyBlockItem item, int sequence) {
        this.player = player;
        this.block = block;
        this.sequence = sequence;

        double miningTime = player.getTimeToMine(item, block.block());

        if (miningTime == -1) {
            // Player can't mine this block - keep running to stall progress
            sendBlockBreak(0);
            this.breakTime = -1;
            this.precisionTarget = null;
            this.nextSchedule = TaskSchedule.tick(1);
            return;
        }

        this.breakTime = Math.max(1, miningTime);
        MineableBlock mineable = MineableBlock.get(block.block());
        boolean precise = mineable != null && (mineable.isOre() || mineable.isDwarvenMetal())
                && HotmPerks.has(HotmService.activeTree(player), "precision_mining");
        this.precisionTarget = precise ? new PrecisionTarget(player, block.pos()) : null;
        this.nextSchedule = TaskSchedule.tick(1);
    }

    public TaskSchedule run() {
        if (nextSchedule.equals(TaskSchedule.stop())) {
            sendBlockBreak(-1);
            return TaskSchedule.stop();
        }

        // If player can't mine this block, continuously send progress 0 to stall
        if (breakTime == -1) {
            sendBlockBreak(0);
            return TaskSchedule.tick(1);
        }

        sendBlockBreak((int) (progress * 10));
        boolean aimed = precisionTarget != null && precisionTarget.update(player);
        progress += (aimed ? PrecisionTarget.SPEED_MULTIPLIER : 1) / breakTime;

        if (progress >= COMPLETE) {
            MinecraftServer.getGlobalEventHandler().call(new PlayerBlockBreakEvent(
                    player,
                player.getInstance(),
                    block.block(),
                    block.block(),
                block.pos().asBlockVec(),
                    BlockFace.BOTTOM));

            this.progress = 0;
            // Handle if the player continues to break the block without a release tick
            MinecraftServer.getSchedulerManager().scheduleNextTick(() -> {
                // Minecraft won't send a cancel digging packet if the player is still holding the block,
                // but our system requires it, so we simulate it here
                HypixelEventHandler.callCustomEvent(new PlayerDamageSkyBlockBlockEvent(
                        player,
                        block.pos(),
                        ClientPlayerActionPacket.Status.CANCELLED_DIGGING,
                        sequence));
                HypixelEventHandler.callCustomEvent(new PlayerDamageSkyBlockBlockEvent(
                        player,
                        block.pos(),
                        ClientPlayerActionPacket.Status.STARTED_DIGGING,
                        sequence));
            });
            return TaskSchedule.stop();
        }

        return nextSchedule;
    }

    public void cancel() {
        sendBlockBreak(-1);
        this.nextSchedule = TaskSchedule.stop();
    }

    private void sendBlockBreak(int damage) {
        int blockId = block.pos().hashCode();
        player.getPlayerConnection().sendPacket(new BlockBreakAnimationPacket(
                blockId,
            block.pos(),
                (byte) damage
        ));
    }

    public record PositionedBlock(Block block, Pos pos) {
    }
}
