package net.swofty.type.skyblockgeneric.entity.mob.ai;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.utility.BlockProps;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

public class RandomRegionStrollGoal extends GoalSelector {

    private static final long DELAY = 2500;
    private static final int MAX_ATTEMPTS = 8;
    /** Like vanilla, mobs nobody is near do not wander; each stroll costs a path search. */
    private static final double PLAYER_RANGE = 32;

    private final int radius;
    private final RegionType type;
    private final boolean avoidWater;

    private long lastStroll;

    public RandomRegionStrollGoal(@NotNull EntityCreature entityCreature, int radius, RegionType type) {
        this(entityCreature, radius, type, false);
    }

    public RandomRegionStrollGoal(@NotNull EntityCreature entityCreature, int radius, RegionType type, boolean avoidWater) {
        super(entityCreature);
        this.radius = radius;
        this.type = type;
        this.avoidWater = avoidWater;
    }

    @Override
    public boolean shouldStart() {
        return System.currentTimeMillis() - lastStroll >= DELAY;
    }

    @Override
    public void start() {
        Instance instance = entityCreature.getInstance();
        if (instance == null || instance.getPlayers().stream().noneMatch(player ->
                player.getDistanceSquared(entityCreature) <= PLAYER_RANGE * PLAYER_RANGE)) return;

        Pos target = pickTarget(instance);
        if (target != null) {
            ((SkyBlockMob) entityCreature).getVanillaNavigator().pathTo(target);
        }
    }

    @Nullable Pos pickTarget(Instance instance) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Pos target = entityCreature.getPosition().add(
                    random.nextInt(-radius, radius + 1), 0, random.nextInt(-radius, radius + 1));
            if (!instance.isChunkLoaded(target)) continue;

            Block block = instance.getBlock(target);
            if (!block.air() || (avoidWater && BlockProps.isWater(block))) continue;

            SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(target);
            if (region != null && region.getType() == type) return target;
        }
        return null;
    }

    @Override
    public void tick(long time) {}

    @Override
    public boolean shouldEnd() {
        return true;
    }

    @Override
    public void end() {
        this.lastStroll = System.currentTimeMillis();
    }
}
