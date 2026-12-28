package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetPieces;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class EndermanBulwarkEffect extends ArmorSetEffect {
    private static final NavigableMap<Integer, Integer> DEFENSE_BY_KILLS = new TreeMap<>(Map.ofEntries(
            Map.entry(100, 20), Map.entry(200, 40), Map.entry(300, 60), Map.entry(500, 90), Map.entry(800, 120),
            Map.entry(1_200, 150), Map.entry(1_750, 180), Map.entry(2_500, 210), Map.entry(3_500, 240),
            Map.entry(5_000, 270), Map.entry(10_000, 310), Map.entry(25_000, 335), Map.entry(50_000, 355),
            Map.entry(75_000, 370), Map.entry(100_000, 380), Map.entry(125_000, 390), Map.entry(150_000, 395),
            Map.entry(200_000, 400)));

    @Override
    public String getName() { return "Enderman Bulwark"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Kill Endermen to accumulate defense",
                "against them.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        List<String> description = new ArrayList<>(getDescription(context));
        int kills = item.getAttributeHandler().getPieceBonusProgress();
        description.add("<7>Piece Bonus: " + statistic(DEFENSE, defenseFor(kills)));
        Map.Entry<Integer, Integer> next = DEFENSE_BY_KILLS.higherEntry(kills);
        if (next != null) {
            description.add("<7>Next Upgrade: " + statistic(DEFENSE, next.getValue())
                    + " <8>(<a>" + StringUtility.commaify(kills) + "<7>/<c>" + StringUtility.commaify(next.getKey()) + "<8>)");
        }
        return description;
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        if (mob.getEntityType() != EntityType.ENDERMAN) return damage;
        double defense = context.player().getStatistics().allStatistics().getOverall(DEFENSE);
        int bulwark = ArmorSetPieces.sum(context, piece -> defenseFor(piece.getAttributeHandler().getPieceBonusProgress()));
        return ZombieBulwarkEffect.withExtraDefense(damage, defense, bulwark);
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (mob.getEntityType() == EntityType.ENDERMAN) ArmorSetPieces.addProgress(context, Integer.MAX_VALUE);
    }

    static int defenseFor(int kills) {
        Map.Entry<Integer, Integer> reached = DEFENSE_BY_KILLS.floorEntry(kills);
        return reached == null ? 0 : reached.getValue();
    }
}
