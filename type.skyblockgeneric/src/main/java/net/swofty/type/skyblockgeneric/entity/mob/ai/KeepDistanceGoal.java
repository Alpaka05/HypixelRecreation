package net.swofty.type.skyblockgeneric.entity.mob.ai;

import java.util.function.BooleanSupplier;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.ai.GoalSelector;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;

/** Follows the target but backs off when it comes closer than {@code distance}, without attacking. */
public class KeepDistanceGoal extends GoalSelector {
    private static final int REPATH_TICKS = 5;

    private final SkyBlockMob mob;
    private final double distance;
    private final BooleanSupplier active;
    private int ticks;

    public KeepDistanceGoal(SkyBlockMob mob, double distance, BooleanSupplier active) {
        super(mob);
        this.mob = mob;
        this.distance = distance;
        this.active = active;
    }

    @Override
    public boolean shouldStart() {
        return active.getAsBoolean() && findTarget() != null;
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public void tick(long time) {
        Entity target = findTarget();
        if (target == null) {
            return;
        }
        mob.lookAt(target);
        if (ticks++ % REPATH_TICKS != 0) {
            return;
        }
        Pos from = mob.getPosition();
        Vec away = from.sub(target.getPosition()).asVec().withY(0);
        if (away.length() > distance + 1) {
            mob.getVanillaNavigator().pathTo(target.getPosition());
        } else if (away.length() < distance) {
            Vec direction = away.isZero() ? new Vec(1, 0, 0) : away.normalize();
            mob.getVanillaNavigator().pathTo(from.add(direction.mul(distance + 1 - away.length())));
        } else {
            mob.getVanillaNavigator().stop();
        }
    }

    @Override
    public boolean shouldEnd() {
        return !active.getAsBoolean() || findTarget() == null;
    }

    @Override
    public void end() {
        mob.getVanillaNavigator().stop();
    }
}
