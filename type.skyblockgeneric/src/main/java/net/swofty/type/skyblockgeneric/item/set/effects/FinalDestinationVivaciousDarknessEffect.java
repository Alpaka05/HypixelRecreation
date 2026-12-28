package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.BONUS_ATTACK_SPEED;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.FEROCITY;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.INTELLIGENCE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class FinalDestinationVivaciousDarknessEffect extends ArmorSetEffect {
    private static final int SOULFLOW_COST = 2;
    private static final long PAID_MS = 5_000;
    private static final long COMBAT_MS = 5_000;
    private static final ItemStatistics BONUS = ItemStatistics.builder().withBase(STRENGTH, 30D)
            .withBase(BONUS_ATTACK_SPEED, 20D).withBase(SPEED, 10D).withMultiplicative(INTELLIGENCE, 1.25D).build();

    private final Map<UUID, Long> inCombatUntil = new ConcurrentHashMap<>();
    private final Map<UUID, Long> poweredUntil = new ConcurrentHashMap<>();

    @Override
    public String getName() { return "Vivacious Darkness"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Costs <3>2⸎ Soulflow <7>per 5s in combat",
                "while <a>sneaking<7>:",
                "<3>⁍ <c>+30 Strength",
                "<3>⁍ <e>+20 Attack Speed",
                "<3>⁍ <f>+10 Speed",
                "<3>⁍ <7>Multiply <b>✎ Intelligence <7>by <b>1.25x",
                "<3>⁍ <c>+200 Ferocity <7>against Endermen",
                "<3>⁍ <a>+100% <7>damage against Endermen");
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        enterCombat(context.player());
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        enterCombat(context.player());
        return damage;
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        keepPowered(context.player());
    }

    private void enterCombat(SkyBlockPlayer player) {
        inCombatUntil.put(player.getUuid(), System.currentTimeMillis() + COMBAT_MS);
        keepPowered(player);
    }

    private synchronized void keepPowered(SkyBlockPlayer player) {
        long now = System.currentTimeMillis();
        if (!player.isSneaking() || now >= inCombatUntil.getOrDefault(player.getUuid(), 0L)
                || now < poweredUntil.getOrDefault(player.getUuid(), 0L)) return;
        DatapointInteger soulflow = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class);
        if (soulflow.getValue() < SOULFLOW_COST) return;
        soulflow.setValue(soulflow.getValue() - SOULFLOW_COST);
        poweredUntil.put(player.getUuid(), now + PAID_MS);
    }

    private boolean isPowered(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        return player.isSneaking() && System.currentTimeMillis() < poweredUntil.getOrDefault(player.getUuid(), 0L);
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return isPowered(context) ? BONUS : ItemStatistics.empty();
    }

    @Override
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, LivingEntity enemy) {
        return enemy.getEntityType() == EntityType.ENDERMAN && isPowered(context)
                ? baseStatistic(FEROCITY, 200) : ItemStatistics.empty();
    }

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return mob.getEntityType() == EntityType.ENDERMAN && isPowered(context) ? damage * 2 : damage;
    }
}
