package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.Entity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class GuardingChestplateEffect extends ArmorSetEffect {
    private static final double RANGE = 10;
    private static final double TANK_RANGE = 30;
    private static final Map<ItemType, Integer> REDUCTION_PERCENT = Map.of(ItemType.STONE_CHESTPLATE, 5,
            ItemType.METAL_CHESTPLATE, 8, ItemType.STEEL_CHESTPLATE, 10);

    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("While in Dungeons, players within <a>10",
                "blocks of you take <a>" + REDUCTION_PERCENT.get(context.registry().getChestplate()) + "% <7>less damage.",
                "This range is extended to <a>30 <7>blocks",
                "while playing as a <b>Tank<7>.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    /** The damage multiplier the strongest chestplate of another nearby player gives {@code player}. */
    public static float multiplierFor(SkyBlockPlayer player) {
        if (player.getDungeonRun() == null || player.getInstance() == null) return 1;
        int best = 0;
        for (Entity entity : player.getInstance().getNearbyEntities(player.getPosition(), TANK_RANGE)) {
            if (!(entity instanceof SkyBlockPlayer guard) || guard == player) continue;
            Integer percent = ArmorSetContext.getWornItems(guard).stream().map(REDUCTION_PERCENT::get)
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (percent == null) continue;
            boolean tank = guard.getDungeonData().getSelectedClass() == DungeonClassType.TANK;
            if (guard.getPosition().distance(player.getPosition()) <= (tank ? TANK_RANGE : RANGE)) best = Math.max(best, percent);
        }
        return 1 - best / 100F;
    }
}
