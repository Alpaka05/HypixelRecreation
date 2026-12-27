package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.Consumer;

/** Flies in a straight line, hits the first player it touches and dies on blocks. */
class MinibossProjectile extends Entity {
    private static final int MAX_AGE_TICKS = 80;
    private static final double HIT_RADIUS = 1.2;

    private final SkyBlockMob shooter;
    private final Vec perTick;
    private final Consumer<SkyBlockPlayer> onHit;
    private int age;

    MinibossProjectile(EntityType type, SkyBlockMob shooter, Vec blocksPerTick, Consumer<SkyBlockPlayer> onHit) {
        super(type);
        this.shooter = shooter;
        this.perTick = blocksPerTick;
        this.onHit = onHit;
        this.hasPhysics = false;
        setNoGravity(true);
    }

    static void shoot(EntityType type, SkyBlockMob shooter, Pos from, Vec direction, double blocksPerTick,
                      Consumer<SkyBlockPlayer> onHit) {
        if (shooter.getInstance() == null) return;
        new MinibossProjectile(type, shooter, direction.mul(blocksPerTick), onHit)
                .setInstance(shooter.getInstance(), from.withDirection(direction));
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null || ++age > MAX_AGE_TICKS || shooter.isRemoved() || shooter.isDead()) {
            remove();
            return;
        }
        Pos next = getPosition().add(perTick);
        if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
            remove();
            return;
        }
        for (SkyBlockPlayer player : MinibossCombat.players(instance)) {
            Pos body = player.getPosition().add(0, player.getBoundingBox().height() / 2, 0);
            if (body.distanceSquared(next) > HIT_RADIUS * HIT_RADIUS) continue;
            onHit.accept(player);
            remove();
            return;
        }
        refreshPosition(next);
    }
}
