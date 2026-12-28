package net.swofty.type.crimsonisle.kuudra;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;

import java.util.function.BiPredicate;

/** Something shot in a straight line, checked in steps of at most one block. */
class KuudraProjectile extends Entity {
    private static final int MAX_AGE_TICKS = 120;

    private final Vec perTick;
    private final BiPredicate<Pos, Boolean> onStep;
    private int age;

    /** @param onStep called with each new position and whether it is inside a block; true ends the flight */
    KuudraProjectile(EntityType type, Vec perTick, BiPredicate<Pos, Boolean> onStep) {
        super(type);
        this.perTick = perTick;
        this.onStep = onStep;
        setNoGravity(true);
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null || ++age > MAX_AGE_TICKS) {
            remove();
            return;
        }
        int steps = (int) Math.ceil(perTick.length());
        Vec step = perTick.div(steps);
        Pos next = getPosition();
        for (int index = 0; index < steps; index++) {
            next = next.add(step);
            if (!instance.isChunkLoaded(next)) {
                remove();
                return;
            }
            boolean blocked = instance.getBlock(next).solid();
            if (onStep.test(next, blocked) || blocked) {
                remove();
                return;
            }
        }
        refreshPosition(next);
    }
}
