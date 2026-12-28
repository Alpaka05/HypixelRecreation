package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Aligned effect of the Gyrokinetic Wand: for 6 seconds, damage is spread over the next 3. */
public final class CellsAlignment {
    private static final long DURATION_MS = 6_000L;
    private static final Map<UUID, CellsAlignment> ALIGNED = new ConcurrentHashMap<>();

    private final SkyBlockPlayer player;
    private final DelayedDamage delayed = new DelayedDamage();
    private volatile long until;
    private volatile Damage lastHit;
    private volatile boolean releasing;

    private CellsAlignment(SkyBlockPlayer player) {
        this.player = player;
    }

    public static void apply(SkyBlockPlayer player) {
        ALIGNED.computeIfAbsent(player.getUuid(), _ -> {
            CellsAlignment alignment = new CellsAlignment(player);
            MinecraftServer.getSchedulerManager().submitTask(alignment::second);
            return alignment;
        }).until = System.currentTimeMillis() + DURATION_MS;
    }

    /** Reduces {@code damage} to the part an aligned player takes at once. */
    public static void split(SkyBlockPlayer player, Damage damage) {
        CellsAlignment alignment = ALIGNED.get(player.getUuid());
        if (alignment == null || alignment.releasing || System.currentTimeMillis() >= alignment.until) {
            return;
        }
        alignment.lastHit = damage;
        damage.setAmount(alignment.delayed.absorb(damage.getAmount()));
        if (damage.getAmount() >= player.getHealth()) {
            alignment.delayed.clear();
        }
    }

    private TaskSchedule second() {
        boolean expired = until != 0 && System.currentTimeMillis() >= until;
        if (player.isRemoved() || expired && delayed.isEmpty()) {
            ALIGNED.remove(player.getUuid(), this);
            return TaskSchedule.stop();
        }
        float due = delayed.release();
        if (due > 0) {
            if (due >= player.getHealth()) {
                delayed.clear();
            }
            releasing = true;
            try {
                player.damage(copy(lastHit, due));
            } finally {
                releasing = false;
            }
        }
        return TaskSchedule.seconds(1);
    }

    private static Damage copy(Damage damage, float amount) {
        return damage instanceof EntityDamage hit
            ? new EntityDamage(hit.getSource(), amount)
            : new Damage(damage.getType(), damage.getSource(), damage.getAttacker(), damage.getSourcePosition(), amount);
    }
}
