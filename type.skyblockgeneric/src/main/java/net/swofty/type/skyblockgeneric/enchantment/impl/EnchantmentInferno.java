package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import net.swofty.type.skyblockgeneric.utility.HitType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EnchantmentInferno extends UltimateEnchantment implements DamageEventEnchant {
    private static final Tag<Map<UUID, Integer>> HITS = Tag.Transient("inferno_hits");
    private static final int HITS_PER_INFERNO = 10;
    private static final int DURATION_SECONDS = 5;

    public EnchantmentInferno() {
        super(37, LOWER_COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET,
                EnchantItemGroups.FISHING_ROD, EnchantItemGroups.AXE, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Every <c>10th <7>hit on a mob spawns an inferno which traps the mob and deals <c>"
                + Math.round(damageShare(level) * 100) + "% <7>of your last hit.";
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (!(target instanceof SkyBlockMob mob) || mob.isDead()) return;
        Map<UUID, Integer> hits = mob.getTag(HITS);
        if (hits == null) {
            hits = new ConcurrentHashMap<>();
            mob.setTag(HITS, hits);
        }
        if (hits.merge(player.getUuid(), 1, Integer::sum) < HITS_PER_INFERNO) return;
        hits.remove(player.getUuid());

        if (!(mob instanceof SlayerBossMob)) mob.freeze(DURATION_SECONDS * 1000L);
        burn(player, mob, (float) (damageDealt * damageShare(level) / DURATION_SECONDS));
    }

    private static double damageShare(int level) {
        return 1 + 0.25 * level;
    }

    private static void burn(SkyBlockPlayer player, SkyBlockMob mob, float damagePerSecond) {
        int[] second = {0};
        mob.scheduler().submitTask(() -> {
            Instance instance = mob.getInstance();
            if (instance == null || mob.isDead()) return TaskSchedule.stop();
            if (second[0]++ == 0) return TaskSchedule.seconds(1);
            instance.sendGroupedPacket(new ParticlePacket(Particle.FLAME, mob.getPosition(),
                    new Vec(0.5, mob.getBoundingBox().height() / 2, 0.5), 0.02F, 30));
            new DamageIndicator().damage(damagePerSecond).pos(mob.getPosition()).critical(false).display(instance);
            mob.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.MAGIC, null, player, player.getPosition(), damagePerSecond)));
            return second[0] > DURATION_SECONDS ? TaskSchedule.stop() : TaskSchedule.seconds(1);
        });
    }
}
