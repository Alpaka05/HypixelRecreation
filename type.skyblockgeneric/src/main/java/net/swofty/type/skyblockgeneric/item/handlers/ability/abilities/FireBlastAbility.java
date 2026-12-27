package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.EntityType;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

import java.util.concurrent.atomic.AtomicInteger;

public class FireBlastAbility extends RegisteredAbility {
    private static final double DAMAGE = 30;
    private static final double SCALING = 1;
    private static final int FIREBALLS = 3;
    private static final int TICKS_BETWEEN_FIREBALLS = 5;
    private static final double BLOCKS_PER_TICK = 1.2;

    public FireBlastAbility() {
        super("FIRE_BLAST", "Fire Blast",
                (_, _) -> "<7>Shoot <a>3 <7>Fireballs which deal <c>30 <7>damage in rapid succession in front of you!",
                AbilityActivation.RIGHT_CLICK, 20 * 30, new AbilityManaCost(150),
                (player, _, _, _) -> {
                    double damage = AbilityDamage.initial(player, DAMAGE, SCALING);
                    AtomicInteger left = new AtomicInteger(FIREBALLS);
                    MinecraftServer.getSchedulerManager().submitTask(() -> {
                        if (!player.isOnline() || left.getAndDecrement() <= 0) return TaskSchedule.stop();
                        new AbilityProjectile(player, EntityType.SMALL_FIREBALL, BLOCKS_PER_TICK)
                                .trail(Particle.FLAME)
                                .onMobHit(mob -> {
                                    AbilityDamage.hit(player, mob, damage);
                                    return false;
                                })
                                .launch();
                        player.getInstance().playSound(Sound.sound(Key.key("entity.ghast.shoot"),
                                Sound.Source.PLAYER, 0.3f, 1f), player.getPosition());
                        return TaskSchedule.tick(TICKS_BETWEEN_FIREBALLS);
                    });
                    return true;
                });
    }
}
