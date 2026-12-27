package net.swofty.type.skyblockgeneric.entity.mob.ai;

import net.minestom.server.collision.BoundingBox;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

/** Drifts through the air of a region in straight lines, like a vanilla ghast. */
public class FlyingStrollGoal extends GoalSelector {
    private static final int MAX_ATTEMPTS = 8;

    private final int radius;
    private final double blocksPerTick;
    private final RegionType type;

    private Pos target;

    public FlyingStrollGoal(@NotNull EntityCreature entityCreature, int radius, double blocksPerTick, RegionType type) {
        super(entityCreature);
        this.radius = radius;
        this.blocksPerTick = blocksPerTick;
        this.type = type;
    }

    @Override
    public boolean shouldStart() {
        if (entityCreature.getAliveTicks() % 20 != 0) return false;
        target = pickTarget();
        return target != null;
    }

    @Override
    public void start() {
    }

    @Override
    public void tick(long time) {
        Pos position = entityCreature.getPosition();
        Vec way = target.sub(position).asVec();
        if (way.length() <= blocksPerTick) {
            target = null;
            return;
        }
        Pos next = position.add(way.normalize().mul(blocksPerTick)).withDirection(way);
        if (!hasRoom(entityCreature.getInstance(), next, entityCreature.getBoundingBox())) {
            target = null;
            return;
        }
        entityCreature.refreshPosition(next);
    }

    @Override
    public boolean shouldEnd() {
        return target == null;
    }

    @Override
    public void end() {
        target = null;
    }

    private @Nullable Pos pickTarget() {
        Instance instance = entityCreature.getInstance();
        if (instance == null) return null;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Pos candidate = entityCreature.getPosition().add(
                    random.nextInt(-radius, radius + 1),
                    random.nextInt(-radius / 4, radius / 4 + 1),
                    random.nextInt(-radius, radius + 1));
            SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(candidate);
            if (region != null && region.getType() == type
                    && hasRoom(instance, candidate, entityCreature.getBoundingBox())) {
                return candidate;
            }
        }
        return null;
    }

    public static boolean hasRoom(Instance instance, Pos position, BoundingBox box) {
        double half = box.width() / 2;
        for (double x : new double[]{-half, half}) {
            for (double z : new double[]{-half, half}) {
                for (double y : new double[]{0, box.height()}) {
                    Pos corner = position.add(x, y, z);
                    if (!instance.isChunkLoaded(corner) || instance.getBlock(corner).solid()) return false;
                }
            }
        }
        return true;
    }
}
