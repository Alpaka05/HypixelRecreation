package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.atomic.AtomicInteger;

public class LeapAbility extends RegisteredAbility {
    private static final double SCALING = 1;
    private static final double RADIUS = 4;
    private static final long STUN_MS = 1000;
    private static final double HORIZONTAL_SPEED = 16;
    private static final double VERTICAL_SPEED = 16;
    private static final int TAKE_OFF_TICKS = 5;
    private static final int MAX_AIR_TICKS = 200;

    public LeapAbility(String id, int damage) {
        super(id, "Leap",
                (_, _) -> "<7>Leap into the air and deal <c>" + StringUtility.commaify(damage)
                        + " <7>damage to nearby enemies upon landing on the ground. Damaged enemies will also be frozen for <a>1 <7>second.",
                AbilityActivation.RIGHT_CLICK, 20, new AbilityMovementManaCost(50),
                (player, _, _, _) -> {
                    leap(player, AbilityDamage.initial(player, damage, SCALING));
                    return true;
                });
    }

    private static void leap(SkyBlockPlayer player, double damage) {
        Instance instance = player.getInstance();
        Vec forward = player.getPosition().withPitch(0).direction();
        player.setVelocity(forward.mul(HORIZONTAL_SPEED).withY(VERTICAL_SPEED));

        AtomicInteger airTicks = new AtomicInteger();
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            int ticks = airTicks.incrementAndGet();
            if (!player.isOnline() || player.getInstance() != instance || ticks > MAX_AIR_TICKS) return TaskSchedule.stop();
            if (ticks < TAKE_OFF_TICKS || !player.isOnGround()) return TaskSchedule.nextTick();

            for (SkyBlockMob mob : AbilityDamage.mobsWithin(instance, player.getPosition(), RADIUS)) {
                if (AbilityDamage.hit(player, mob, damage) > 0) mob.freeze(STUN_MS);
            }
            instance.sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, player.getPosition(), new Vec(1.5, 0.2, 1.5), 0, 5));
            instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 0.5f, 1f), player.getPosition());
            return TaskSchedule.stop();
        });
    }
}
