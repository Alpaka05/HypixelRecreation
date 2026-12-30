package net.swofty.type.skyblockgeneric.skilltree;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * The held tool flying to the block it is thrown at.
 */
public final class ThrownTool {
    public static final int RANGE = 20;
    private static final double BLOCKS_PER_TICK = 1.5;

    private ThrownTool() {
    }

    public static void fly(SkyBlockPlayer player, Pos start, Point target, Runnable onImpact) {
        Instance instance = player.getInstance();
        Point center = target.add(0.5, 0.5, 0.5);
        int flightTicks = Math.max(1, (int) Math.ceil(start.distance(center) / BLOCKS_PER_TICK));

        Entity thrown = new Entity(EntityType.ITEM_DISPLAY);
        thrown.setNoGravity(true);
        ItemDisplayMeta meta = (ItemDisplayMeta) thrown.getEntityMeta();
        meta.setItemStack(player.getItemInMainHand());
        meta.setPosRotInterpolationDuration(flightTicks);
        thrown.setInstance(instance, start);
        thrown.scheduler().scheduleNextTick(() -> thrown.teleport(start.withCoord(center)));

        player.scheduler().buildTask(() -> {
            thrown.remove();
            if (player.getInstance() == instance) onImpact.run();
        }).delay(TaskSchedule.tick(flightTicks + 1)).schedule();
    }
}
