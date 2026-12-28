package net.swofty.type.crimsonisle.dojo.tests;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.monster.zombie.ZombieMeta;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ForceSession extends DojoSession {
    private static final int PLATFORM_RADIUS = 9;
    private static final int LIFETIME_TICKS = 202;
    private static final int MAX_ZOMBIES = 12;
    private static final float KNOCKBACK = 1.1f;

    private final Map<EntityCreature, Target> zombies = new HashMap<>();
    private int nextSpawnTick;

    public ForceSession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.FORCE, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.POLISHED_BLACKSTONE_BRICKS);
    }

    @Override
    protected void giveItems() {
        player.getInventory().setItemStack(0, item(Material.STICK, "<6>Knockback Stick"));
    }

    @Override
    protected boolean endsOnFall() {
        return false;
    }

    @Override
    protected void onTick() {
        if (getTicks() >= nextSpawnTick && zombies.size() < MAX_ZOMBIES) {
            spawnZombie();
            nextSpawnTick = getTicks() + Math.max(15, 35 - getTicks() / 120);
        }

        for (Map.Entry<EntityCreature, Target> entry : List.copyOf(zombies.entrySet())) {
            EntityCreature zombie = entry.getKey();
            Target target = entry.getValue();
            if (arena.isBelowFloor(zombie.getPosition())) {
                addPoints(target.kind.points);
                remove(zombie);
            } else if (getTicks() > target.expiresAt) {
                remove(zombie);
            } else if (getTicks() % 10 == 0 && getTicks() > target.stunnedUntil) {
                zombie.getNavigator().setPathTo(player.getPosition());
            }
        }
    }

    private void spawnZombie() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Kind kind = Kind.roll(random.nextInt(100));
        EntityCreature zombie = new EntityCreature(EntityType.ZOMBIE);
        zombie.setHelmet(ItemStack.of(kind.helmet));
        if (kind.baby) zombie.editEntityMeta(ZombieMeta.class, meta -> meta.setBaby(true));
        name(zombie, kind.points > 0 ? "<a>+{}" : "<c>{}", kind.points);

        int range = PLATFORM_RADIUS - 2;
        Pos position = arena.standingOn(random.nextInt(-range, range + 1), 0, random.nextInt(-range, range + 1));
        zombies.put(zombie, new Target(kind, getTicks() + LIFETIME_TICKS));
        spawn(zombie, position);
    }

    private void remove(EntityCreature zombie) {
        zombies.remove(zombie);
        despawn(zombie);
    }

    @Override
    protected void onAttack(Entity entity) {
        if (!(entity instanceof EntityCreature zombie) || !zombies.containsKey(zombie)) return;
        Target target = zombies.get(zombie);
        target.expiresAt = getTicks() + LIFETIME_TICKS;
        target.stunnedUntil = getTicks() + 15;
        zombie.getNavigator().setPathTo(null);
        double yaw = Math.toRadians(player.getPosition().yaw());
        zombie.takeKnockback(KNOCKBACK, Math.sin(yaw), -Math.cos(yaw));
    }

    private static final class Target {
        private final Kind kind;
        private int expiresAt;
        private int stunnedUntil;

        private Target(Kind kind, int expiresAt) {
            this.kind = kind;
            this.expiresAt = expiresAt;
        }
    }

    @RequiredArgsConstructor
    private enum Kind {
        IRON(Material.IRON_HELMET, 10, false),
        GOLD(Material.GOLDEN_HELMET, 20, false),
        DIAMOND(Material.DIAMOND_HELMET, 30, true),
        NEGATIVE(Material.LEATHER_HELMET, -30, false);

        private final Material helmet;
        private final int points;
        private final boolean baby;

        private static Kind roll(int percent) {
            if (percent < 45) return IRON;
            if (percent < 70) return GOLD;
            return percent < 80 ? DIAMOND : NEGATIVE;
        }
    }
}
