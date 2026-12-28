package net.swofty.type.crimsonisle.dojo.tests;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityProjectile;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.item.handlers.bow.BowRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class MasterySession extends DojoSession {
    static final int TARGET_LIFETIME_TICKS = 131;

    private static final int PLATFORM_RADIUS = 3;
    private static final int PHASE_TICKS = 44;
    private static final int SPAWN_INTERVAL_TICKS = 40;
    private static final int MIN_DISTANCE = 9;
    private static final int MAX_DISTANCE = 14;

    private final Map<BlockVec, Integer> targets = new HashMap<>();

    public MasterySession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.MASTERY, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.SMOOTH_SANDSTONE);
    }

    @Override
    protected void giveItems() {
        player.getInventory().setItemStack(0, item(Material.BOW, "<e>Bow"));
        player.getInventory().setItemStack(9, item(Material.ARROW, "<f>Arrow"));
    }

    @Override
    protected boolean endsOnFall() {
        return false;
    }

    @Override
    protected void onTick() {
        if (getTicks() % SPAWN_INTERVAL_TICKS == 1) spawnTarget();
        for (Map.Entry<BlockVec, Integer> target : List.copyOf(targets.entrySet())) {
            int age = getTicks() - target.getValue();
            if (age >= TARGET_LIFETIME_TICKS) {
                removeTarget(target.getKey());
            } else {
                arena.set(target.getKey(), blockAt(age));
            }
        }
    }

    private void spawnTarget() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double angle = random.nextDouble(Math.PI * 2);
        double distance = random.nextDouble(MIN_DISTANCE, MAX_DISTANCE);
        BlockVec position = arena.at((int) Math.round(Math.cos(angle) * distance), random.nextInt(1, 7),
                (int) Math.round(Math.sin(angle) * distance));
        targets.putIfAbsent(position, getTicks());
        arena.set(position, blockAt(0));
    }

    private void removeTarget(BlockVec position) {
        targets.remove(position);
        arena.set(position, Block.AIR);
    }

    @Override
    protected void onArrowHit(BlockVec position) {
        Integer spawnedAt = targets.get(position);
        if (spawnedAt == null) return;
        addPoints(pointsAt(getTicks() - spawnedAt));
        removeTarget(position);
    }

    public static EntityProjectile shootArrow(SkyBlockPlayer shooter, double power) {
        Pos position = shooter.getPosition();
        EntityProjectile arrow = new EntityProjectile(shooter, EntityType.ARROW);
        arrow.scheduleRemove(Duration.ofSeconds(3));
        arrow.setVelocity(BowRegistry.calculateArrowVelocity(position.pitch(), position.yaw(), power));
        arrow.setInstance(shooter.getInstance(), position.add(0, shooter.getEyeHeight() - 0.1, 0));
        return arrow;
    }

    static int pointsAt(int age) {
        if (age < PHASE_TICKS) return 8;
        return age < PHASE_TICKS * 2 ? 16 : 32;
    }

    private static Block blockAt(int age) {
        return switch (pointsAt(age)) {
            case 8 -> Block.LIME_WOOL;
            case 16 -> Block.YELLOW_WOOL;
            default -> Block.RED_WOOL;
        };
    }
}
