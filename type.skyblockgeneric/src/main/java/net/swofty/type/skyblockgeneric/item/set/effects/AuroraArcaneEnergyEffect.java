package net.swofty.type.skyblockgeneric.item.set.effects;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.impl.StackingArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;

import java.util.List;

public final class AuroraArcaneEnergyEffect extends StackingArmorSetEffect {
    private static final int[] MISSILES = {3, 4, 4, 5, 5};
    private static final double MISSILE_DAMAGE = 5000;
    private static final double MISSILE_SCALING = 0.3;
    private static final double MISSILE_RANGE = 15;
    private static final int MISSILE_LIFETIME_TICKS = 40;

    @Override
    public String getName() { return "Arcane Energy"; }

    @Override
    protected String getSymbol() { return "Ѫ"; }

    @Override
    protected long getGainCooldown(ArmorSetContext context) {
        return (long) context.tierValue(1000, 1000, 700, 500);
    }

    @Override
    protected long getDrainTime(ArmorSetContext context) { return 4000; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Every <green>" + number(getGainCooldown(context) / 1000D, 1) + "s</green>, dealing <aqua>Magic Damage</aqua> from an",
                "ability grants <red>1</red> stack of <gold>Ѫ Arcane Energy</gold>.",
                "Lose <red>1</red> stack after <red>4s</red> of not gaining a stack.",
                "",
                "<gold>Ability: Homing Missiles</gold>  <yellow><bold>SNEAK</bold></yellow>",
                "At <red>10</red> stacks, sneak to reset your",
                "stacks and shoot <green>" + MISSILES[context.lowestTier().ordinal()] + "</green> homing missiles",
                "dealing <red>5,000 Damage</red> each."
        );
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType == SetHitType.MAGIC) gainStack(context);
    }

    @Override
    public void onSneak(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        List<SkyBlockMob> targets = AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), MISSILE_RANGE);
        if (targets.isEmpty() || !consumeStacks(context, getMaximumStacks(context))) return;

        double damage = AbilityDamage.calculate(player.getStatistics().allStatistics(), MISSILE_DAMAGE, MISSILE_SCALING);
        for (int i = 0; i < MISSILES[context.lowestTier().ordinal()]; i++) {
            shootMissile(player, targets.get(i % targets.size()), damage, i * 2);
        }
        player.getInstance().playSound(
                Sound.sound(Key.key("entity.blaze.shoot"), Sound.Source.PLAYER, 1f, 1.5f), player.getPosition());
    }

    private static void shootMissile(SkyBlockPlayer player, SkyBlockMob target, double damage, int delay) {
        MinecraftServer.getSchedulerManager().submitTask(new java.util.function.Supplier<>() {
            private Pos position = player.getPosition().add(0, player.getEyeHeight(), 0);
            private int age = -1;

            @Override
            public TaskSchedule get() {
                if (++age == 0 && delay > 0) return TaskSchedule.tick(delay);
                if (age > MISSILE_LIFETIME_TICKS || target.isDead() || target.isRemoved()
                        || target.getInstance() != player.getInstance()) return TaskSchedule.stop();

                Vec path = target.getPosition().add(0, target.getEyeHeight() / 2, 0).sub(position).asVec();
                if (path.length() <= 1) {
                    AbilityDamage.deal(player, target, damage, DamageType.INDIRECT_MAGIC);
                    return TaskSchedule.stop();
                }
                position = position.add(path.normalize());
                target.getInstance().sendGroupedPacket(new ParticlePacket(Particle.WITCH, position, Vec.ZERO, 0, 2));
                return TaskSchedule.nextTick();
            }
        });
    }
}
