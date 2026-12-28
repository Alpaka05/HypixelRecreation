package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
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

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class CrimsonDominusEffect extends StackingArmorSetEffect {
    private static final double[] SWING_RANGE = {0.05, 0.1, 0.1, 0.1, 0.1};
    private static final double[] FEROCITY = {0, 0, 1, 2, 2};
    private static final double[] SWIPE_DAMAGE = {0.5, 0.625, 0.75, 0.875, 1};
    private static final double INFERNAL_DAMAGE = 0.1;
    private static final double SWIPE_REACH = 5;
    private static final double SWIPE_WIDTH = 1.5;

    @Override
    public String getName() { return "Dominus"; }

    @Override
    protected String getSymbol() { return "ᝐ"; }

    @Override
    protected long getGainCooldown(ArmorSetContext context) {
        return (long) context.tierValue(1500, 1500, 1000, 500);
    }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        int tier = context.lowestTier().ordinal();
        String swingRange = "<sbstat:swing_range:+" + number(SWING_RANGE[tier], 2) + ">";
        String bonuses = switch (context.lowestTier()) {
            case BASIC, HOT -> swingRange;
            case BURNING, FIERY -> swingRange + " and "
                    + statistic(ItemStatistic.FEROCITY, FEROCITY[tier]);
            case INFERNAL -> swingRange + ", "
                    + statistic(ItemStatistic.FEROCITY, FEROCITY[tier]) + " and <red>+10% Damage</red>";
        };
        return List.of(
                "Every <green>" + number(getGainCooldown(context) / 1000D, 1) + "s</green>, melee attacks grant <red>1</red> stack of",
                "<gold>ᝐ Dominus</gold>. Lose <red>1</red> stack after <red>" + getDrainTime(context) / 1000 + "s</red> of not",
                "gaining a stack.",
                "",
                "Each stack grants " + bonuses + ".",
                "",
                "At <red>10</red> stacks <light_purple>swipe</light_purple> in a random direction",
                "dealing <red>" + number(swipeMultiplier(context), 2) + "x</red> Swipe Damage to mobs in its path."
        );
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        int stacks = getStacks(context);
        if (stacks == 0) return ItemStatistics.empty();
        int tier = context.lowestTier().ordinal();
        ItemStatistics.Builder statistics = ItemStatistics.builder()
                .withBase(ItemStatistic.SWING_RANGE, SWING_RANGE[tier] * stacks)
                .withBase(ItemStatistic.FEROCITY, FEROCITY[tier] * stacks);
        if (context.lowestTier() == KuudraTier.INFERNAL) {
            statistics.withAdditive(ItemStatistic.DAMAGE, INFERNAL_DAMAGE * stacks);
        }
        return statistics.build();
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType != SetHitType.MELEE) return;
        gainStack(context);
        if (isFullyStacked(context)) swipe(context, mob, damage);
    }

    /** Swipes ignore additive damage bonuses, so the ones contained in the melee hit are divided out again. */
    static double swipeDamage(double meleeDamage, double additiveMultiplier, double swipeMultiplier) {
        return meleeDamage / additiveMultiplier * swipeMultiplier;
    }

    static double swipeMultiplier(ArmorSetContext context) {
        return SWIPE_DAMAGE[context.lowestTier().ordinal()] * context.tierValue(1, 1, 2, 3);
    }

    private static void swipe(ArmorSetContext context, SkyBlockMob target, float meleeDamage) {
        SkyBlockPlayer player = context.player();
        if (target.getInstance() == null) return;

        Pos center = target.getPosition();
        Vec direction = new Vec(1, 0, 0).rotateAroundY(ThreadLocalRandom.current().nextDouble(Math.PI * 2));
        double additive = player.getStatistics().attackStatistics(target, false).getAdditive(ItemStatistic.DAMAGE);
        double damage = swipeDamage(meleeDamage, additive, swipeMultiplier(context));

        for (double offset = -SWIPE_REACH; offset <= SWIPE_REACH; offset += 0.5) {
            target.getInstance().sendGroupedPacket(new ParticlePacket(Particle.SWEEP_ATTACK,
                    center.add(direction.mul(offset)).add(0, 1, 0), Vec.ZERO, 0, 1));
        }

        List<SkyBlockMob> path = AbilityDamage.nearbyMobs(target.getInstance(), center, SWIPE_REACH + 1).stream()
                .filter(mob -> isInPath(mob.getPosition().sub(center).asVec(), direction))
                .sorted(Comparator.comparingDouble(mob -> mob.getPosition().sub(center).asVec().dot(direction)))
                .toList();
        for (int i = 0; i < path.size(); i++) {
            AttackService.applyHit(player, path.get(i), (float) (i == 0 ? damage * 2 : damage), false);
        }
    }

    private static boolean isInPath(Vec offset, Vec direction) {
        Vec flat = offset.withY(0);
        double along = flat.dot(direction);
        return Math.abs(along) <= SWIPE_REACH && flat.sub(direction.mul(along)).length() <= SWIPE_WIDTH;
    }
}
