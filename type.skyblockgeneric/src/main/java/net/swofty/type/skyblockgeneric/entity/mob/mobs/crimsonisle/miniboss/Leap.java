package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;

/** A scripted jump: a parabola from one spot to another. */
record Leap(Pos from, Pos to, double height, int duration) {

    Pos at(int tick) {
        double progress = Math.clamp((double) tick / duration, 0, 1);
        double arc = 4 * height * progress * (1 - progress);
        return new Pos(
                from.x() + (to.x() - from.x()) * progress,
                from.y() + (to.y() - from.y()) * progress + arc,
                from.z() + (to.z() - from.z()) * progress,
                from.yaw(), from.pitch());
    }
}
