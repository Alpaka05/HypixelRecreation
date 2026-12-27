package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.block.Block;

/**
 * One wave of the Inferno Demonlord's fire pits (DDR Apocalypse).
 *
 * <p>Up to five small crosses of orange terracotta appear in the floor near the player and turn to
 * fire 1.5 s later; standing in one burns. The floor really changes: AlpakaAddons' fire pit marker
 * and SkyHanni's warning work from exactly these block updates (a block turning into clay or
 * terracotta during the fight), and the marker goes away when the block is turned back.
 */
public final class FirePits {
    private static final Vec[] CROSS = {
        Vec.ZERO, new Vec(1, 0, 0), new Vec(-1, 0, 0), new Vec(0, 0, 1), new Vec(0, 0, -1)
    };
    private static final int PITS = 5;
    private static final double SPREAD = 5;
    public static final int WARN_TICKS = 30;
    public static final int BURN_TICKS = 80;

    private final ArenaBlocks arena;
    private final List<Point> floor = new ArrayList<>();
    private int age;

    private FirePits(ArenaBlocks arena) {
        this.arena = arena;
    }

    /** Opens a wave: one pit under {@code around}, the others close by. */
    public static FirePits open(ArenaBlocks arena, Pos around) {
        FirePits wave = new FirePits(arena);
        wave.openPit(around);
        for (int i = 1; i < PITS; i++) {
            wave.openPit(around.add((Math.random() - 0.5) * 2 * SPREAD, 0, (Math.random() - 0.5) * 2 * SPREAD));
        }
        arena.instance().playSound(Sound.sound(Key.key("block.fire.ambient"), Sound.Source.HOSTILE, 1f, 1f), around);
        return wave;
    }

    /** Moves the wave on by a tick; false once it has burned out and the floor is back. */
    public boolean tick() {
        age++;
        if (age == WARN_TICKS) {
            floor.forEach(point -> arena.place(point.add(0, 1, 0), Block.FIRE));
        }
        if (age < WARN_TICKS + BURN_TICKS) {
            return true;
        }
        for (Point point : floor) {
            arena.restore(point.add(0, 1, 0));
            arena.restore(point);
        }
        return false;
    }

    /** Whether this is a tick on which the fire hurts: once a second while it burns. */
    public boolean burnsNow() {
        return age >= WARN_TICKS && (age - WARN_TICKS) % 20 == 0;
    }

    public boolean covers(Pos position) {
        return floor.stream().anyMatch(point ->
            position.blockX() == point.blockX() && position.blockZ() == point.blockZ()
                && position.y() >= point.blockY() + 1 && position.y() < point.blockY() + 2);
    }

    public List<Point> floor() {
        return List.copyOf(floor);
    }

    private void openPit(Pos centre) {
        for (Vec offset : CROSS) {
            Point block = arena.findFloor(centre.add(offset), 1);
            if (block != null && arena.place(block, Block.ORANGE_TERRACOTTA)) {
                floor.add(block);
            }
        }
    }
}
