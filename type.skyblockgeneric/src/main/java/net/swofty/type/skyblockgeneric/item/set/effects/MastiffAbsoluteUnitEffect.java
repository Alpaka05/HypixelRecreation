package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MastiffAbsoluteUnitEffect extends ArmorSetEffect {
    private static final float HEAL = 150F;
    private static final long HEAL_COOLDOWN_MS = 1_000L;
    private static final double DEFENSE_CAP = 300;
    private static final double MAX_HEALTH_BONUS = 0.4;

    private final Map<UUID, Long> healedAt = new ConcurrentHashMap<>();

    @Override
    public String getName() { return "Absolute Unit"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Heal <sbstat:health:150> when hit. <dark_gray>(1s cooldown)</dark_gray>",
                "Gain <red>+1%</red> Health per <sbstat:critical_damage:20>. <dark_gray>(Max 40%)</dark_gray>",
                "Gain <sbstat:critical_damage:+1> per <sbstat:defense:2>.",
                "Your Defense is capped at <sbstat:defense:300>.");
    }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        double defense = total.getOverall(ItemStatistic.DEFENSE);
        if (defense > DEFENSE_CAP) {
            total = ItemStatistics.add(total, ItemStatistics.builder()
                    .withMultiplicative(ItemStatistic.DEFENSE, DEFENSE_CAP / defense).build());
            defense = DEFENSE_CAP;
        }
        total = total.addBase(ItemStatistic.CRITICAL_DAMAGE, Math.max(0, defense) / 2);
        double healthBonus = Math.min(MAX_HEALTH_BONUS, total.getOverall(ItemStatistic.CRITICAL_DAMAGE) / 20 / 100);
        return ItemStatistics.add(total, ItemStatistics.builder()
                .withMultiplicative(ItemStatistic.HEALTH, 1 + healthBonus).build());
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        long now = System.currentTimeMillis();
        if (player != null && now - healedAt.getOrDefault(player.getUuid(), 0L) >= HEAL_COOLDOWN_MS) {
            healedAt.put(player.getUuid(), now);
            player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + HEAL));
        }
        return damage;
    }
}
