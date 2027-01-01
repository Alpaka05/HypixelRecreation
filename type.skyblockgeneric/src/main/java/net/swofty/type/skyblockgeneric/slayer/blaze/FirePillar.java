package net.swofty.type.skyblockgeneric.slayer.blaze;

import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A Fire Pillar: four orange blocks that have to be hit 8 times within 7 seconds, or it explodes
 * for everybody fighting the boss.
 *
 * <p>Its name tag reads {@code §6§l7s §c§l8 hits} and counts down every second; SkyHanni's
 * pattern is {@code §6§l(?<seconds>.*)s §c§l8 hits} (the 8 is fixed there, so the tag always says
 * 8) and Skyblocker's {@code (\d+)s \d+ hits}. Every second hit takes a block off the top. Hits
 * are left clicks on the pillar's blocks.
 */
public final class FirePillar {
    public static final int HEIGHT = 4;
    public static final int HITS = 8;
    public static final int SECONDS = 7;
    private static final Map<BlockKey, FirePillar> BY_BLOCK = new ConcurrentHashMap<>();

    private final ArenaBlocks arena;
    private final Point base;
    private final NameTagStand tag;
    private int hitsLeft = HITS;
    private int ticksLeft = SECONDS * 20;
    private State state = State.STANDING;

    private FirePillar(ArenaBlocks arena, Point base) {
        this.arena = arena;
        this.base = base;
        for (int i = 0; i < HEIGHT; i++) {
            arena.place(base.add(0, i, 0), Block.ORANGE_CONCRETE);
            BY_BLOCK.put(key(arena.instance(), base.add(0, i, 0)), this);
        }
        tag = new NameTagStand(label());
        tag.setInstance(arena.instance(), new Pos(base.blockX() + 0.5, base.blockY() + HEIGHT + 0.3, base.blockZ() + 0.5));
        sound("entity.blaze.shoot", 1.5f, 0.6f);
    }

    /** Where a fireball thrown from {@code from} in a random direction comes down; null without a floor. */
    public static @Nullable Point findLanding(ArenaBlocks arena, Pos from) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = Math.random() * Math.PI * 2;
            double distance = 3 + Math.random() * 4;
            Point floor = arena.findFloor(from.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance), HEIGHT);
            if (floor != null) {
                return floor.add(0, 1, 0);
            }
        }
        return null;
    }

    /** Raises a pillar standing on {@code base}; null if something took the spot in the meantime. */
    public static @Nullable FirePillar raise(ArenaBlocks arena, Point base) {
        return arena.isFloor(base.sub(0, 1, 0), HEIGHT) ? new FirePillar(arena, base) : null;
    }

    /** A left click on {@code block}; true if it was a pillar block. */
    public static boolean hit(Instance instance, Point block) {
        FirePillar pillar = BY_BLOCK.get(key(instance, block));
        if (pillar == null) {
            return false;
        }
        pillar.hit();
        return true;
    }

    public static void hit(SkyBlockPlayer player, Point block) {
        FirePillar pillar = BY_BLOCK.get(key(player.getInstance(), block));
        if (pillar == null) {
            return;
        }
        for (int hits = ReforgeBonuses.firePillarHits(player) * WispPets.firePillarHits(player); hits > 0; hits--) {
            if (!pillar.hit()) continue;
            ReforgeBonuses.onFirePillarBroken(player);
            WispPets.onFirePillarBroken(player);
        }
    }

    /** Moves the countdown on by a tick. */
    public synchronized State tick() {
        if (state != State.STANDING) {
            return state;
        }
        ticksLeft--;
        if (ticksLeft <= 0) {
            sound("entity.generic.explode", 2f, 1f);
            remove();
            state = State.EXPLODED;
        } else if (ticksLeft % 20 == 0) {
            tag.setText(label());
        }
        return state;
    }

    public synchronized void remove() {
        if (state != State.STANDING) {
            return;
        }
        state = State.DESTROYED;
        tag.remove();
        for (int i = 0; i < HEIGHT; i++) {
            takeBlock(i);
        }
    }

    /** Returns true if this hit broke the pillar. */
    private synchronized boolean hit() {
        if (state != State.STANDING) {
            return false;
        }
        hitsLeft--;
        sound("block.stone.hit", 1f, 1.2f);
        if (hitsLeft <= 0) {
            sound("block.fire.extinguish", 1f, 1f);
            remove();
        } else if (hitsLeft % 2 == 0) {
            takeBlock(hitsLeft / 2);
        }
        return hitsLeft <= 0;
    }

    private void takeBlock(int height) {
        Point point = base.add(0, height, 0);
        if (BY_BLOCK.remove(key(arena.instance(), point), this)) {
            arena.restore(point);
        }
    }

    private void sound(String name, float volume, float pitch) {
        arena.instance().playSound(Sound.sound(Key.key(name), Sound.Source.HOSTILE, volume, pitch), base);
    }

    private Text label() {
        return Text.of("<6><l>{}s <c><l>{} hits", ticksLeft / 20, HITS);
    }

    private static BlockKey key(Instance instance, Point point) {
        return new BlockKey(instance, point.blockX(), point.blockY(), point.blockZ());
    }

    public enum State {
        STANDING,
        DESTROYED,
        EXPLODED
    }

    private record BlockKey(Instance instance, int x, int y, int z) {
    }
}
