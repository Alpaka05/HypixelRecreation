package net.swofty.type.skyblockgeneric.entity.mob.ai;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * The Dive Ghast's attack: it ignites audibly a few times, then rushes at where its target stood and
 * explodes, hurting players it reached. The ghast is gone afterwards, without a kill.
 */
public class DiveAttackGoal extends GoalSelector {
    private static final int IGNITE_TICKS = 40;
    private static final int TICKS_BETWEEN_IGNITIONS = 10;
    private static final double BLOCKS_PER_TICK = 1.2;
    private static final double BLAST_RADIUS = 3;

    private final SkyBlockMob mob;
    private Entity target;
    private int fuse;
    private Pos destination;

    public DiveAttackGoal(SkyBlockMob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public boolean shouldStart() {
        if (mob.getAliveTicks() % 20 != 0) return false;
        target = findTarget();
        return target != null;
    }

    @Override
    public void start() {
        fuse = IGNITE_TICKS;
        destination = null;
    }

    @Override
    public void tick(long time) {
        Instance instance = mob.getInstance();
        if (fuse > 0) {
            mob.lookAt(target);
            if (fuse % TICKS_BETWEEN_IGNITIONS == 0) {
                Pos top = mob.getPosition().add(0, mob.getBoundingBox().height(), 0);
                instance.playSound(Sound.sound(Key.key("entity.creeper.primed"), Sound.Source.HOSTILE, 2f, 1f), top);
                mob.sendPacketToViewers(new ParticlePacket(Particle.FLAME, false, false, top, new Vec(1, 0.3, 1), 0.02f, 20));
            }
            fuse--;
            return;
        }
        if (destination == null) destination = target.getPosition();

        Vec way = destination.sub(mob.getPosition()).asVec();
        Pos next = mob.getPosition().add(way.normalize().mul(BLOCKS_PER_TICK));
        if (way.length() <= BLOCKS_PER_TICK || !instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
            explode(instance);
            return;
        }
        mob.refreshPosition(next.withDirection(way));
    }

    @Override
    public boolean shouldEnd() {
        return target == null || target.isRemoved() || target.getInstance() != mob.getInstance();
    }

    @Override
    public void end() {
        target = null;
    }

    private void explode(Instance instance) {
        Pos center = mob.getPosition();
        mob.sendPacketToViewers(new ParticlePacket(Particle.EXPLOSION_EMITTER, false, false, center, Vec.ZERO, 0, 1));
        instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.HOSTILE, 4f, 1f), center);
        for (Entity nearby : instance.getNearbyEntities(center, BLAST_RADIUS)) {
            if (nearby instanceof SkyBlockPlayer player && !player.isDead()) mob.attack(player, false);
        }
        mob.despawnQuietly();
    }
}
