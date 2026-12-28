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
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;

import java.util.concurrent.atomic.AtomicInteger;

public class StarfallAbility extends RegisteredAbility {
    private static final double DAMAGE_PER_SECOND = 300;
    private static final double SCALING = 0.3;
    private static final int TICKS_PER_HIT = 5;
    private static final int DURATION_TICKS = 100;
    private static final double RANGE = 10;
    private static final double SIZE = 3;
    private static final double STARLIGHT_ARMOR_SIZE = 4;

    public StarfallAbility() {
        super("STARFALL", "Starfall",
                (_, _) -> "<7>Shower stars in a <f>3 blocks <7>area for <a>5s<7>, dealing <c>300 <7>damage per second to mobs within.",
                AbilityActivation.RIGHT_CLICK, 40, new AbilityManaCost(100),
                (player, _, _, _) -> {
                    boolean starlight = player.getArmorSet() == ArmorSetRegistry.STARLIGHT;
                    double halfSize = (starlight ? STARLIGHT_ARMOR_SIZE : SIZE) / 2;
                    AtomicInteger hitsLeft = new AtomicInteger((starlight ? 2 : 1) * DURATION_TICKS / TICKS_PER_HIT);
                    double damage = AbilityDamage.initial(player, DAMAGE_PER_SECOND * TICKS_PER_HIT / 20, SCALING);

                    Instance instance = player.getInstance();
                    Pos center = TeleportPath.crosshair(player, RANGE);
                    MinecraftServer.getSchedulerManager().submitTask(() -> {
                        if (!player.isOnline() || player.getInstance() != instance || hitsLeft.getAndDecrement() <= 0) {
                            return TaskSchedule.stop();
                        }
                        for (SkyBlockMob mob : AbilityDamage.mobsWithin(instance, center, halfSize * Math.sqrt(2) + 1)) {
                            Vec offset = mob.getPosition().sub(center).asVec();
                            if (Math.abs(offset.x()) > halfSize || Math.abs(offset.z()) > halfSize) continue;
                            AbilityDamage.hit(player, mob, damage);
                        }
                        Pos cloud = center.add(0, 3, 0);
                        instance.sendGroupedPacket(new ParticlePacket(Particle.CLOUD, cloud, new Vec(halfSize / 2, 0.1, halfSize / 2), 0, 8));
                        instance.sendGroupedPacket(new ParticlePacket(Particle.FIREWORK, center.add(0, 1.5, 0),
                                new Vec(halfSize / 2, 0.7, halfSize / 2), 0.01f, 5));
                        instance.playSound(Sound.sound(Key.key("entity.bat.hurt"), Sound.Source.PLAYER, 0.1f, 1f), center);
                        return TaskSchedule.tick(TICKS_PER_HIT);
                    });
                    return true;
                });
    }
}
