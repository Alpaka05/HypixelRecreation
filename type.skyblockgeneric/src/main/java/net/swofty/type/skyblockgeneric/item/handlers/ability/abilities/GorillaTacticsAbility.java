package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;

/** The Tactical Insertion: marks a spot, returns there and burns what stands around it. */
public final class GorillaTacticsAbility extends RegisteredAbility {
    private static final int RETURN_TICKS = 60;
    private static final double BURN_RADIUS = 3;
    private static final double BURN_SHARE = 0.1;
    private static final int BURN_SECONDS = 6;
    private static final Tag<DoubleAdder> DAMAGE_DEALT = Tag.Transient("gorilla-tactics-damage");

    public GorillaTacticsAbility() {
        super("GORILLA_TACTICS", "Gorilla Tactics",
                (_, _) -> "<7>Marks your location and teleport back there after <a>3s<7>.\n\n<7>On coming back, <6>burn <7>enemies within <b>3 <7>blocks and set your <c>❤ Health <7>to HALF of what it was.\n\n<7>The <6>burn <7>deals <c>10% <7>of ALL damage you dealt within the <a>3s<7>, spread over <6>6s<7>.",
                AbilityActivation.RIGHT_CLICK, 400, new AbilityManaCost(200),
                (player, _, _, _) -> {
                    Instance instance = player.getInstance();
                    Pos mark = player.getPosition();
                    player.setTag(DAMAGE_DEALT, new DoubleAdder());
                    CrimsonWeapons.particles(instance, Particle.FLAME, mark, 1, 20);
                    player.playSound(Sound.sound(Key.key("item.flintandsteel.use"), Sound.Source.PLAYER, 1f, 1f));
                    player.scheduler().buildTask(() -> comeBack(player, instance, mark))
                            .delay(TaskSchedule.tick(RETURN_TICKS)).schedule();
                    return true;
                });
    }

    public static void onDamageDealt(SkyBlockPlayer player, double damage) {
        DoubleAdder dealt = player.getTag(DAMAGE_DEALT);
        if (dealt != null) dealt.add(damage);
    }

    private static void comeBack(SkyBlockPlayer player, Instance instance, Pos mark) {
        double burn = player.getTag(DAMAGE_DEALT).sum() * BURN_SHARE;
        player.removeTag(DAMAGE_DEALT);
        if (player.isDead() || player.getInstance() != instance) return;

        player.teleport(mark);
        player.setHealth(player.getHealth() / 2);
        CrimsonWeapons.particles(instance, Particle.FLAME, mark, BURN_RADIUS, 60);
        instance.playSound(Sound.sound(Key.key("entity.enderman.teleport"), Sound.Source.PLAYER, 1f, 1f), mark);
        if (burn > 0) {
            AbilityDamage.mobsWithin(instance, mark, BURN_RADIUS)
                    .forEach(mob -> burn(player, mob, (float) (burn / BURN_SECONDS)));
        }
    }

    private static void burn(SkyBlockPlayer player, SkyBlockMob mob, float damagePerSecond) {
        mob.getEntityMeta().setOnFire(true);
        AtomicInteger ticks = new AtomicInteger();
        mob.scheduler().submitTask(() -> {
            int tick = ticks.getAndIncrement();
            if (tick > 0) AttackService.applyHit(player, mob, damagePerSecond, false, HitType.ENCHANTMENT);
            if (tick < BURN_SECONDS && !mob.isDead() && !player.isRemoved()) return TaskSchedule.tick(20);
            mob.getEntityMeta().setOnFire(false);
            return TaskSchedule.stop();
        });
    }
}
