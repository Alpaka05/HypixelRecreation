package net.swofty.type.crimsonisle.dojo.tests;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.block.Block;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TenacitySession extends DojoSession {
    private static final int PLATFORM_RADIUS = 12;
    private static final int POINTS_PER_SECOND = 5;
    private static final int TICKS_PER_GHAST = 50 * TICKS_PER_SECOND;
    private static final int SHOT_INTERVAL_TICKS = 80;
    private static final int FIREBALL_LIFETIME_TICKS = 100;
    private static final double FIREBALL_SPEED = 0.9;
    private static final float KNOCKBACK = 0.8f;
    private static final int[][] CORNERS = {{1, 1}, {-1, -1}, {1, -1}, {-1, 1}};

    private final List<Entity> ghasts = new ArrayList<>();
    private final Map<Entity, Fireball> fireballs = new HashMap<>();

    public TenacitySession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.TENACITY, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.NETHER_BRICKS);
    }

    @Override
    protected void onTick() {
        if (getTicks() % TICKS_PER_SECOND == 0) addPoints(POINTS_PER_SECOND);
        if (ghasts.size() < CORNERS.length && getTicks() >= ghasts.size() * TICKS_PER_GHAST) spawnGhast();

        for (int index = 0; index < ghasts.size(); index++) {
            Entity ghast = ghasts.get(index);
            if (getTicks() % 10 == 0) ghast.lookAt(player.getPosition());
            if ((getTicks() + index * SHOT_INTERVAL_TICKS / CORNERS.length) % SHOT_INTERVAL_TICKS == 0) shoot(ghast);
        }
        List.copyOf(fireballs.entrySet()).forEach(entry -> moveFireball(entry.getKey(), entry.getValue()));
    }

    private void spawnGhast() {
        int[] corner = CORNERS[ghasts.size()];
        if (!ghasts.isEmpty()) player.sendMessage("<c>The ghast is becoming more frustrated...");
        Entity ghast = new Entity(EntityType.GHAST);
        ghast.setNoGravity(true);
        ghasts.add(ghast);
        spawn(ghast, arena.standingOn(corner[0] * 20, 8, corner[1] * 20));
    }

    private void shoot(Entity ghast) {
        Pos from = ghast.getPosition().add(0, 2, 0);
        Vec direction = player.getPosition().sub(from).asVec().normalize();
        Entity fireball = new Entity(EntityType.FIREBALL);
        fireball.setNoGravity(true);
        fireballs.put(fireball, new Fireball(direction.mul(FIREBALL_SPEED), getTicks() + FIREBALL_LIFETIME_TICKS));
        spawn(fireball, from.add(direction.mul(3)));
    }

    private void moveFireball(Entity entity, Fireball fireball) {
        Pos next = entity.getPosition().add(fireball.velocity());
        boolean hitsPlayer = next.distance(player.getPosition().add(0, 0.9, 0)) < 1.2;
        boolean hitsPlatform = !arena.get(next.asBlockVec()).air();
        if (hitsPlayer || hitsPlatform) explode(next);
        if (hitsPlayer || hitsPlatform || getTicks() > fireball.expiresAt()) {
            fireballs.remove(entity);
            despawn(entity);
            return;
        }
        entity.teleport(next);
    }

    private void explode(Pos position) {
        BlockVec center = position.asBlockVec();
        int floor = arena.getCenter().blockY();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (Math.abs(x) + Math.abs(z) > 1) continue;
                arena.set(new BlockVec(center.blockX() + x, floor, center.blockZ() + z), Block.AIR);
            }
        }
        Vec away = player.getPosition().sub(position).asVec();
        if (away.length() < 3) player.takeKnockback(KNOCKBACK, -away.x(), -away.z());
    }

    private record Fireball(Vec velocity, int expiresAt) {
    }
}
