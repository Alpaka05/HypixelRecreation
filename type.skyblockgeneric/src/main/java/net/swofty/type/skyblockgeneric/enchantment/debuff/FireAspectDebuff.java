package net.swofty.type.skyblockgeneric.enchantment.debuff;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentDuplex;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class FireAspectDebuff {
    private static final int TICKS_PER_SECOND = 20;
    private static final Map<UUID, Fire> BURNING = new ConcurrentHashMap<>();

    private FireAspectDebuff() {
    }

    /** Hitting a burning mob again only renews the fire, it keeps ticking once per second. */
    public static void ignite(SkyBlockPlayer player, SkyBlockMob mob, double damagePerSecond, int seconds) {
        Fire fire = new Fire(player, (float) damagePerSecond, seconds);
        if (BURNING.put(mob.getUuid(), fire) != null) return;

        mob.scheduler().buildTask(() ->
                mob.scheduler().submitTask(() -> burn(mob) ? TaskSchedule.tick(TICKS_PER_SECOND) : TaskSchedule.stop())
        ).delay(TaskSchedule.tick(TICKS_PER_SECOND)).schedule();
    }

    public static void extinguish(UUID mobId) {
        BURNING.remove(mobId);
    }

    static boolean burn(SkyBlockMob mob) {
        Fire fire = BURNING.get(mob.getUuid());
        if (fire == null || mob.isRemoved() || mob.isDead()) {
            BURNING.remove(mob.getUuid());
            return false;
        }

        Pos position = mob.getPosition();
        float damage = (float) (fire.damagePerSecond() * EnchantmentDuplex.fireDamageMultiplier(mob));
        mob.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.PLAYER_ATTACK, null, fire.player(),
                fire.player().getPosition(), damage)));
        if (mob.getInstance() != null) {
            new DamageIndicator().damage(damage).pos(position).critical(false).display(mob.getInstance());
            mob.getInstance().sendGroupedPacket(new ParticlePacket(Particle.FLAME, false, false,
                    position.x(), position.y() + mob.getEyeHeight(), position.z(), 0.3F, 0.3F, 0.3F, 0.02F, 5));
        }

        if (fire.secondsLeft() <= 1) {
            BURNING.remove(mob.getUuid(), fire);
            return false;
        }
        BURNING.replace(mob.getUuid(), fire, new Fire(fire.player(), fire.damagePerSecond(), fire.secondsLeft() - 1));
        return true;
    }

    private record Fire(SkyBlockPlayer player, float damagePerSecond, int secondsLeft) {
    }
}
