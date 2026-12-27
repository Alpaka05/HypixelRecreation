package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class SpiderBulwarkEffect extends ArmorSetEffect {
    private static final List<PlayerItemOrigin> ARMOR = List.of(PlayerItemOrigin.HELMET,
            PlayerItemOrigin.CHESTPLATE, PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS);
    private static final TreeMap<Integer, Integer> DEFENSE_BY_KILLS = new TreeMap<>(Map.ofEntries(
            Map.entry(0, 0), Map.entry(50, 20), Map.entry(300, 45), Map.entry(1_000, 80), Map.entry(2_000, 110),
            Map.entry(3_000, 135), Map.entry(5_000, 160), Map.entry(7_500, 180), Map.entry(10_000, 200),
            Map.entry(15_000, 215), Map.entry(25_000, 235), Map.entry(50_000, 250), Map.entry(100_000, 270),
            Map.entry(200_000, 280), Map.entry(500_000, 285)));

    @Override
    public String getName() { return "Spider Bulwark"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Kill Spiders to accumulate Defense against them on each armor piece.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    public static int defenseFor(int kills) {
        return DEFENSE_BY_KILLS.floorEntry(Math.max(0, kills)).getValue();
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        if (player == null || !mob.getMobTypes().contains(MobType.ARTHROPOD)) return damage;
        int bulwark = 0;
        for (SkyBlockItem piece : player.getArmor()) {
            if (belongsTo(context, piece)) bulwark += defenseFor(piece.getAttributeHandler().getSpiderKills());
        }
        if (bulwark == 0) return damage;
        double defense = Math.max(0, player.getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE));
        return (float) (damage * (100 + defense) / (100 + defense + bulwark));
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (context.player() == null || !mob.getMobTypes().contains(MobType.ARTHROPOD)) return;
        for (PlayerItemOrigin origin : ARMOR) {
            if (!belongsTo(context, new SkyBlockItem(origin.getStack(context.player())))) continue;
            context.player().updateItem(origin, piece ->
                    piece.getAttributeHandler().setSpiderKills(piece.getAttributeHandler().getSpiderKills() + 1));
        }
    }

    private static boolean belongsTo(ArmorSetContext context, SkyBlockItem piece) {
        return context.registry().getItemTypes().contains(piece.getAttributeHandler().getPotentialType());
    }
}
