package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.concurrent.atomic.AtomicInteger;

public class BurningSoulsAbility extends RegisteredAbility {
    private static final double TOTAL_DAMAGE = 30_000;
    private static final double SCALING = 0.1;
    private static final int SECONDS = 5;
    private static final double CENTER_DISTANCE = 4;
    private static final double RADIUS = 4;

    public BurningSoulsAbility() {
        super("BURNING_SOULS", "Burning Souls",
                (_, _) -> "<7>Gain <a>+75 Defense <7>for <a>5s <7>and cast vortex of flames towards enemies, dealing up to <c>30,000 <7>over <a>5 <7>seconds.",
                AbilityActivation.RIGHT_CLICK, 20 * SECONDS, new AbilityManaCost(400),
                (player, _, _, _) -> {
                    player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                            .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.DEFENSE, 75D).build())
                            .withExpirationInMs(SECONDS * 1000L)
                            .withDisplayName("Burning Souls")
                            .build());
                    player.playSound(Sound.sound(Key.key("entity.piglin.angry"), Sound.Source.PLAYER, 0.3f, 2f));

                    double damagePerSecond = AbilityDamage.initial(player, TOTAL_DAMAGE / SECONDS, SCALING);
                    Instance instance = player.getInstance();
                    Pos center = player.getPosition().add(player.getPosition().withPitch(0).direction().mul(CENTER_DISTANCE));
                    AtomicInteger secondsLeft = new AtomicInteger(SECONDS);
                    MinecraftServer.getSchedulerManager().submitTask(() -> {
                        if (!player.isOnline() || player.getInstance() != instance || secondsLeft.getAndDecrement() <= 0) {
                            return TaskSchedule.stop();
                        }
                        for (SkyBlockMob mob : AbilityDamage.mobsWithin(instance, center, RADIUS)) {
                            AbilityDamage.hit(player, mob, damagePerSecond);
                        }
                        instance.sendGroupedPacket(new ParticlePacket(Particle.FLAME, center.add(0, 1, 0),
                                new Vec(RADIUS / 2, 1, RADIUS / 2), 0.02f, 80));
                        return TaskSchedule.seconds(1);
                    });
                    return true;
                });
    }
}
