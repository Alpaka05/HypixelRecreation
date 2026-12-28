package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** The Voodoo Doll's volley of nine arrows around the targeted monster. */
public final class AcupunctureAbility extends RegisteredAbility {
    private static final double SCALING = 1;
    private static final double RANGE = 18;
    /* Hypixel does not publish the numbers below. */
    private static final double VOLLEY_DISTANCE = 3;
    private static final int FLIGHT_TICKS = 5;
    private static final double HIT_RADIUS = 1.5;
    private static final double SLOW_PERCENT = 50;

    public AcupunctureAbility(String id, int damagePerSecond, int seconds, int mana, int cooldownTicks) {
        super(id, "Acupuncture",
                (_, _) -> "<7>Shoot arrows from every direction around the targeted monster.\n\n<7>Monsters hit by at least one arrow are slowed and receive <c>"
                        + StringUtility.commaify(damagePerSecond) + " <7>damage/s for <a>" + seconds + "s<7>.",
                AbilityActivation.RIGHT_CLICK, cooldownTicks, new AbilityManaCost(mana),
                (player, _, _, _) -> {
                    List<SkyBlockMob> inSight = AbilityDamage.mobsInSight(player, RANGE, 0);
                    if (inSight.isEmpty()) return false;
                    SkyBlockMob target = inSight.getFirst();

                    double damage = AbilityDamage.initial(player, damagePerSecond, SCALING);
                    volley(target);
                    player.getInstance().playSound(Sound.sound(Key.key("entity.arrow.shoot"),
                            Sound.Source.PLAYER, 1f, 1f), target.getPosition());
                    target.scheduler().buildTask(() -> pierce(player, target, damage, seconds))
                            .delay(TaskSchedule.tick(FLIGHT_TICKS)).schedule();
                    return true;
                });
    }

    private static void pierce(SkyBlockPlayer player, SkyBlockMob target, double damage, int seconds) {
        List<SkyBlockMob> pierced = AbilityDamage.mobsWithin(target.getInstance(), target.getPosition(), HIT_RADIUS);
        for (SkyBlockMob mob : pierced) {
            mob.slow(SLOW_PERCENT, seconds * 1000L);
            AtomicInteger left = new AtomicInteger(seconds);
            mob.scheduler().submitTask(() -> {
                if (player.isRemoved() || mob.isDead()) return TaskSchedule.stop();
                AbilityDamage.hit(player, mob, damage);
                return left.getAndDecrement() > 0 ? TaskSchedule.tick(20) : TaskSchedule.stop();
            });
        }
    }

    /** Four arrows from the sides, four from the diagonals at 45° downwards and one from above. */
    private static void volley(SkyBlockMob target) {
        Pos center = target.getPosition().add(0, target.getBoundingBox().height() / 2, 0);
        for (int side = 0; side < 4; side++) {
            Vec horizontal = new Vec(1, 0, 0).rotateAroundY(side * Math.PI / 2);
            arrow(target, center, horizontal);
            arrow(target, center, horizontal.rotateAroundY(Math.PI / 4).withY(1).normalize());
        }
        arrow(target, center, new Vec(0, 1, 0));
    }

    private static void arrow(SkyBlockMob target, Pos center, Vec from) {
        Entity arrow = new Entity(EntityType.ARROW);
        arrow.setNoGravity(true);
        arrow.setInstance(target.getInstance(), center.add(from.mul(VOLLEY_DISTANCE)).withDirection(from.neg()));
        arrow.setVelocity(from.neg().mul(VOLLEY_DISTANCE * 20 / FLIGHT_TICKS));
        arrow.scheduleRemove(Duration.ofMillis(FLIGHT_TICKS * 50L));
    }
}
