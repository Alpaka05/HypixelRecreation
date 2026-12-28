package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public final class ShadowFuryAbility extends RegisteredAbility {
    private static final double RADIUS = 12;
    private static final int MAX_TARGETS = 5;
    /* Hypixel does not publish the numbers below. */
    private static final int TICKS_PER_TARGET = 5;
    private static final long ROOT_MS = 1_000;
    private static final double DISTANCE_BEHIND = 1;

    public ShadowFuryAbility() {
        super("SHADOW_FURY", "Shadow Fury",
                (_, _) -> "<7>Rapidly teleports you to up to <b>5 <7>enemies within <e>12 <7>blocks, rooting each of them and allowing you to hit them.",
                AbilityActivation.RIGHT_CLICK, 300, new NoAbilityCost(),
                (player, _, _, _) -> {
                    Pos start = player.getPosition();
                    List<SkyBlockMob> targets = AbilityDamage.mobsWithin(player.getInstance(), start, RADIUS).stream()
                            .sorted(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(start)))
                            .limit(MAX_TARGETS)
                            .toList();
                    if (targets.isEmpty()) return false;

                    Iterator<SkyBlockMob> remaining = targets.iterator();
                    player.scheduler().submitTask(() -> {
                        if (player.isDead() || !remaining.hasNext()) return TaskSchedule.stop();
                        strike(player, remaining.next());
                        return TaskSchedule.tick(TICKS_PER_TARGET);
                    });
                    return true;
                });
    }

    private static void strike(SkyBlockPlayer player, SkyBlockMob mob) {
        if (mob.isDead() || mob.isRemoved() || mob.getInstance() != player.getInstance()) return;
        mob.freeze(ROOT_MS);
        player.teleport(behind(mob, TeleportPath.passableIn(player.getInstance())));
        player.getInstance().playSound(Sound.sound(Key.key("entity.enderman.teleport"),
                Sound.Source.PLAYER, 1f, 1f), player.getPosition());
        AbilityDamage.meleeHit(player, mob, new SkyBlockItem(player.getItemInMainHand()), 1);
    }

    private static Pos behind(SkyBlockMob mob, Predicate<BlockVec> passable) {
        Pos target = mob.getPosition().withPitch(0);
        Vec facing = target.direction();
        Pos behind = target.sub(facing.mul(DISTANCE_BEHIND));
        BlockVec feet = behind.asBlockVec();
        return passable.test(feet) && passable.test(feet.add(0, 1, 0)) ? behind : target;
    }
}
