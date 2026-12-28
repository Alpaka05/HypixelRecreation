package net.swofty.type.crimsonisle.kuudra;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;

import java.util.ArrayList;
import java.util.List;

/** The four tentacles, which slam onto a highlighted spot and grow back after they were killed. */
@RequiredArgsConstructor
class KuudraTentacles {
    private static final int COUNT = 4;
    private static final int REGROW_TICKS = 20 * 20;
    private static final int SLAM_INTERVAL_TICKS = 10 * 20;
    private static final int WARNING_TICKS = 2 * 20;
    private static final double SLAM_RADIUS = 4;
    private static final double BALLISTA_RADIUS = 10;
    private static final int[] PART_SIZES = {10, 7, 4};
    private static final double BLOCKS_PER_SIZE = 0.52;

    private final KuudraRun run;
    private final List<Tentacle> tentacles = new ArrayList<>();

    void grow() {
        for (int index = 0; index < COUNT; index++) {
            Tentacle tentacle = new Tentacle();
            tentacle.slamAtTick = run.getTick() + SLAM_INTERVAL_TICKS * (index + 1) / COUNT;
            tentacles.add(tentacle);
            spawn(tentacle);
        }
    }

    private void spawn(Tentacle tentacle) {
        List<Pos> free = new ArrayList<>(run.isInLair()
                ? KuudraArena.TENTACLES.stream().map(spot -> KuudraArena.towards(spot, 28).withY(0)).toList()
                : KuudraArena.TENTACLES);
        tentacles.stream().filter(other -> other.spot != null).forEach(other -> free.remove(other.spot));
        tentacle.spot = free.get(run.random().nextInt(free.size()));
        tentacle.mob = new KuudraMob(run, KuudraMobType.TENTACLE);
        tentacle.mob.setInstance(run.instance(), tentacle.spot);
        double height = 13 * BLOCKS_PER_SIZE;
        for (int size : PART_SIZES) {
            MobPart part = new MobPart(EntityType.MAGMA_CUBE, tentacle.mob);
            part.editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(size));
            part.setNoGravity(true);
            part.setInstance(run.instance(), tentacle.spot.add(0, height, 0));
            tentacle.parts.add(part);
            height += size * BLOCKS_PER_SIZE;
        }
    }

    void tick() {
        for (Tentacle tentacle : tentacles) {
            if (tentacle.mob == null) {
                if (run.getTick() >= tentacle.regrowsAtTick) spawn(tentacle);
                continue;
            }
            int left = tentacle.slamAtTick - run.getTick();
            if (left > WARNING_TICKS || tentacle.mob.isFrozen()) continue;
            if (tentacle.target == null) {
                List<KuudraMember> targets = run.fighters();
                if (targets.isEmpty()) continue;
                tentacle.target = targets.get(run.random().nextInt(targets.size())).getPlayer().getPosition();
            }
            if (left > 0) {
                if (left % 5 == 0) highlight(tentacle.target);
                continue;
            }
            slam(tentacle);
            tentacle.target = null;
            tentacle.slamAtTick = run.getTick() + SLAM_INTERVAL_TICKS;
        }
    }

    private void highlight(Pos target) {
        for (int step = 0; step < 24; step++) {
            double angle = 2 * Math.PI * step / 24;
            run.instance().sendGroupedPacket(new ParticlePacket(Particle.FLAME,
                    target.add(Math.cos(angle) * SLAM_RADIUS, 0.2, Math.sin(angle) * SLAM_RADIUS), Vec.ZERO, 0, 1));
        }
    }

    private void slam(Tentacle tentacle) {
        run.playSound("entity.generic.explode", 0.6F);
        for (KuudraMember member : run.fighters()) {
            Pos position = member.getPlayer().getPosition();
            if (position.withY(0).distance(tentacle.target.withY(0)) > SLAM_RADIUS) continue;
            run.hurt(tentacle.mob, member, KuudraMobType.TENTACLE.damage(run.getTier()));
        }
        if (KuudraArena.fromCenter(tentacle.target) <= BALLISTA_RADIUS) run.getSupplies().onBallistaSlammed();
    }

    void onDeath(KuudraMob mob) {
        for (Tentacle tentacle : tentacles) {
            if (tentacle.mob != mob) continue;
            tentacle.clear();
            tentacle.target = null;
            tentacle.regrowsAtTick = run.getTick() + REGROW_TICKS;
            tentacle.slamAtTick = tentacle.regrowsAtTick + SLAM_INTERVAL_TICKS;
        }
    }

    void remove() {
        for (Tentacle tentacle : tentacles) {
            KuudraMob mob = tentacle.mob;
            tentacle.clear();
            if (mob != null) mob.despawnQuietly();
        }
        tentacles.clear();
    }

    private static final class Tentacle {
        private final List<MobPart> parts = new ArrayList<>();
        private KuudraMob mob;
        private Pos spot;
        private Pos target;
        private int slamAtTick;
        private int regrowsAtTick;

        private void clear() {
            parts.forEach(MobPart::remove);
            parts.clear();
            mob = null;
            spot = null;
        }
    }
}
