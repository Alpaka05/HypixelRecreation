package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Consumer;

public abstract class ZombieBulwarkEffect extends ArmorSetEffect {
    private static final String KILLS_ATTRIBUTE = "zombie_kills";
    private static final NavigableMap<Integer, Integer> DEFENSE_BY_KILLS = new TreeMap<>(Map.ofEntries(
            Map.entry(50, 20), Map.entry(300, 50), Map.entry(1_000, 90), Map.entry(2_000, 120),
            Map.entry(3_000, 150), Map.entry(5_000, 180), Map.entry(7_500, 200), Map.entry(10_000, 220),
            Map.entry(15_000, 240), Map.entry(25_000, 260), Map.entry(50_000, 280), Map.entry(100_000, 300),
            Map.entry(200_000, 310), Map.entry(500_000, 315)));

    @Override
    public String getName() { return "Zombie Bulwark"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Kill Zombies to accumulate Defense against them.");
    }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        List<String> description = new ArrayList<>(getDescription(context));
        int kills = kills(item);
        description.add("<7>Piece Bonus: " + statistic(ItemStatistic.DEFENSE, defenseFor(kills)));
        Map.Entry<Integer, Integer> next = DEFENSE_BY_KILLS.higherEntry(kills);
        if (next != null) {
            description.add("<7>Next Upgrade: " + statistic(ItemStatistic.DEFENSE, next.getValue())
                    + " <8>(<a>" + StringUtility.commaify(kills) + "<7>/<c>" + StringUtility.commaify(next.getKey()) + "<8>)");
        }
        return description;
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        if (!mob.getMobTypes().contains(MobType.UNDEAD)) return damage;
        double defense = context.player().getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE);
        return withExtraDefense(damage, defense, totalDefense(context));
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (!mob.getMobTypes().contains(MobType.UNDEAD)) return;
        SkyBlockPlayer player = context.player();
        countKill(context, player.getChestplate(), player::setChestplate);
        countKill(context, player.getLeggings(), player::setLeggings);
        countKill(context, player.getBoots(), player::setBoots);
    }

    static int defenseFor(int kills) {
        Map.Entry<Integer, Integer> reached = DEFENSE_BY_KILLS.floorEntry(kills);
        return reached == null ? 0 : reached.getValue();
    }

    static int totalDefense(ArmorSetContext context) {
        int total = 0;
        for (SkyBlockItem item : context.player().getArmor()) {
            if (isPieceOf(context, item)) total += defenseFor(kills(item));
        }
        return total;
    }

    /** Damage that already went through {@code defense}, as if there had been {@code extra} more of it. */
    static float withExtraDefense(float damage, double defense, double extra) {
        double current = Math.max(0, defense);
        return (float) (damage * (100D + current) / (100D + current + extra));
    }

    private static void countKill(ArmorSetContext context, ItemStack stack, Consumer<ItemStack> equip) {
        SkyBlockItem item = new SkyBlockItem(stack);
        if (!isPieceOf(context, item)) return;
        item.getAttribute(KILLS_ATTRIBUTE).setValue(kills(item) + 1);
        equip.accept(PlayerItemUpdater.playerUpdate(context.player(), item.getItemStack()).build());
    }

    private static boolean isPieceOf(ArmorSetContext context, SkyBlockItem item) {
        return context.registry().getItemTypes().contains(item.getAttributeHandler().getPotentialType());
    }

    private static int kills(SkyBlockItem item) {
        return (int) item.getAttribute(KILLS_ATTRIBUTE).getValue();
    }
}
