package net.swofty.type.crimsonisle.dojo.tests;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.block.Block;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

public class ControlSession extends DojoSession {
    private static final int PLATFORM_RADIUS = 10;
    private static final int MAX_POINTS_PER_SECOND = 9;
    private static final int MAX_FOCUS_TICKS = 5 * TICKS_PER_SECOND;
    private static final double PRECISE_DISTANCE = 0.5;
    private static final double LOOSE_DISTANCE = 2;
    private static final double MIN_PLAYER_DISTANCE = 3;

    private final EntityCreature skeleton = new EntityCreature(EntityType.WITHER_SKELETON);
    private Pos destination;
    private double accuracySum;
    private int focus = MAX_FOCUS_TICKS;

    public ControlSession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.CONTROL, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.POLISHED_BLACKSTONE_BRICKS);
    }

    @Override
    protected void giveItems() {
        skeleton.setNoGravity(true);
        destination = randomDestination();
        spawn(skeleton, arena.standingOn(6, 0, 0));
    }

    @Override
    protected void onTick() {
        moveSkeleton();

        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        double accuracy = accuracy(eyes, eyes.direction(), skeleton.getPosition().add(0, skeleton.getEyeHeight(), 0));
        accuracySum += accuracy;
        focus = accuracy > 0 ? Math.min(MAX_FOCUS_TICKS, focus + 1) : focus - 1;
        if (focus <= 0) {
            finish();
            return;
        }
        if (getTicks() % TICKS_PER_SECOND == 0) {
            int gained = (int) Math.round(accuracySum / TICKS_PER_SECOND * MAX_POINTS_PER_SECOND);
            if (gained > 0) addPoints(gained);
            accuracySum = 0;
        }
    }

    private void moveSkeleton() {
        Pos position = skeleton.getPosition();
        double speed = 0.12 + 0.1 * getTicks() / (getTest().getDurationSeconds() * TICKS_PER_SECOND);
        Vec step = destination.sub(position).asVec();
        if (step.length() <= speed || destination.distance(player.getPosition()) < MIN_PLAYER_DISTANCE) {
            destination = randomDestination();
            return;
        }
        Pos next = position.add(step.normalize().mul(speed));
        skeleton.teleport(next.withDirection(step));
    }

    private Pos randomDestination() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Pos position;
        do {
            position = arena.standingOn(random.nextInt(-PLATFORM_RADIUS, PLATFORM_RADIUS + 1), 0,
                    random.nextInt(-PLATFORM_RADIUS, PLATFORM_RADIUS + 1));
        } while (position.distance(player.getPosition()) < MIN_PLAYER_DISTANCE);
        return position;
    }

    /** 1 when the line of sight passes within half a block of the target, falling to 0 at two blocks. */
    static double accuracy(Pos eyes, Vec direction, Pos target) {
        Vec toTarget = target.sub(eyes).asVec();
        double along = toTarget.dot(direction);
        if (along <= 0) return 0;
        double distance = toTarget.sub(direction.mul(along)).length();
        if (distance <= PRECISE_DISTANCE) return 1;
        return Math.max(0, (LOOSE_DISTANCE - distance) / (LOOSE_DISTANCE - PRECISE_DISTANCE));
    }
}
