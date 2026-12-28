package net.swofty.type.skyblockgeneric.item.set.effects;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.impl.StackingArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.List;

public final class FervorFervorEffect extends StackingArmorSetEffect {
    private static final double MAXIMUM_DAMAGE = 25_000_000;
    private static final int SECOND_POUND_DELAY_TICKS = 10;

    @Override
    public String getName() { return "Fervor"; }

    @Override
    protected String getSymbol() { return "҉"; }

    @Override
    protected long getGainCooldown(ArmorSetContext context) {
        return (long) context.tierValue(1500, 1500, 1000, 500);
    }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Every <green>" + number(getGainCooldown(context) / 1000D, 1) + "s</green>, attacking a mob grants <red>1</red> stack of",
                "<gold>҉ Fervor</gold>. Lose <red>1</red> stack after <red>" + getDrainTime(context) / 1000 + "s</red> of not gaining",
                "a stack."
        );
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        gainStack(context);
    }

    @Override
    public void onSneak(ArmorSetContext context) {
        if (!consumeStacks(context, getMaximumStacks(context))) return;

        SkyBlockPlayer player = context.player();
        int radius = groundPoundRadius(context.lowestTier());
        groundPound(player, radius);
        if (groundPounds(context.lowestTier()) > 1) {
            MinecraftServer.getSchedulerManager().scheduleTask(() -> groundPound(player, radius),
                    TaskSchedule.tick(SECOND_POUND_DELAY_TICKS), TaskSchedule.stop());
        }
    }

    static int groundPounds(KuudraTier tier) {
        return tier.compareTo(KuudraTier.BURNING) >= 0 ? 2 : 1;
    }

    static int groundPoundRadius(KuudraTier tier) {
        return 6 + tier.ordinal();
    }

    static double groundPoundDamage(ItemStatistics statistics) {
        double effectiveHealth = statistics.getOverall(ItemStatistic.HEALTH)
                * (1 + statistics.getOverall(ItemStatistic.DEFENSE) / 100);
        return Math.min(MAXIMUM_DAMAGE, effectiveHealth);
    }

    private static void groundPound(SkyBlockPlayer player, int radius) {
        if (player.getInstance() == null) return;
        float damage = (float) groundPoundDamage(player.getStatistics().allStatistics());
        player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, player.getPosition(),
                new Vec(radius / 2D, 0.2, radius / 2D), 0, radius * 4));
        player.getInstance().playSound(
                Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 0.8f), player.getPosition());
        AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), radius)
                .forEach(mob -> AttackService.applyHit(player, mob, damage, false));
    }
}
