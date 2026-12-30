package net.swofty.type.dungeon.entity;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.swofty.type.dungeon.user.DungeonPlayer;

/** A boss' skulls, balloons and other shots: straight flight, hurts the first living player it touches. */
public class DungeonProjectile extends Entity {
    private static final int MAX_AGE_TICKS = 80;
    /** Players are found by their feet, but shots fly at the height of their body. */
    private static final double BODY_HEIGHT = 1;
    private final CatacombsMob shooter;
    private final Vec perTick;
    private final double damage;
    private int age;

    public DungeonProjectile(CatacombsMob shooter, EntityType type, Vec perTick, double damage) {
        super(type);
        this.shooter = shooter;
        this.perTick = perTick;
        this.damage = damage;
        setNoGravity(true);
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null || ++age > MAX_AGE_TICKS || shooter.isRemoved()) {
            remove();
            return;
        }
        Pos next = getPosition().add(perTick);
        if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
            remove();
            return;
        }
        for (Entity nearby : instance.getNearbyEntities(next.sub(0, BODY_HEIGHT, 0), 1.2)) {
            if (nearby instanceof DungeonPlayer player && !player.isGhost()) {
                shooter.attackFor(player, damage);
                remove();
                return;
            }
        }
        refreshPosition(next);
    }
}
