package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_CHANCE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_DAMAGE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.INTELLIGENCE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.MENDING;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class AdaptiveClassEffect extends ArmorSetEffect {
    private static final long REPEATED_HIT_MS = 10_000;

    private final Map<UUID, Hit> lastHits = new ConcurrentHashMap<>();

    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants additional bonuses based on your",
                "selected dungeon class!",
                "<b>Berserk<7>: <c>+20 Strength",
                "<b>Healer<7>: <a>+5 Mending<7>, <c>+40 Health",
                "<b>Mage<7>: <b>+50 Intelligence",
                "<b>Tank<7>: <a>+30 Defense <7>and reduces damage",
                "<7>taken by <b>5% <7>for each piece you have equipped",
                "<7>if you are hit by the same monster within <e>10",
                "<7>seconds.",
                "<b>Archer<7>: <9>+5 Crit Chance<7>, <9>+15 Crit Damage");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        if (context.player().getDungeonRun() == null) return ItemStatistics.empty();
        return ItemStatistics.multiply(perPiece(context.player().getDungeonData().getSelectedClass()), context.wornPieces());
    }

    static ItemStatistics perPiece(DungeonClassType dungeonClass) {
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        return (switch (dungeonClass) {
            case BERSERK -> statistics.withBase(STRENGTH, 20D);
            case HEALER -> statistics.withBase(MENDING, 5D).withBase(HEALTH, 40D);
            case MAGE -> statistics.withBase(INTELLIGENCE, 50D);
            case TANK -> statistics.withBase(DEFENSE, 30D);
            case ARCHER -> statistics.withBase(CRITICAL_CHANCE, 5D).withBase(CRITICAL_DAMAGE, 15D);
        }).build();
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        if (player.getDungeonRun() == null || player.getDungeonData().getSelectedClass() != DungeonClassType.TANK) return damage;
        long now = System.currentTimeMillis();
        Hit previous = lastHits.put(player.getUuid(), new Hit(mob.getUuid(), now));
        return previous != null && previous.mob().equals(mob.getUuid()) && now - previous.at() < REPEATED_HIT_MS
                ? damage * (1 - 0.05F * context.wornPieces()) : damage;
    }

    private record Hit(UUID mob, long at) {
    }
}
