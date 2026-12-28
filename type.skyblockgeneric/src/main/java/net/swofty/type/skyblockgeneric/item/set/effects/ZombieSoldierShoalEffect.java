package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class ZombieSoldierShoalEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Shoal"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gain <sbstat:defense:+30> for each Zombie",
                "Soldier Set within <a>30 <7>blocks.");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (player.getInstance() == null) return ItemStatistics.empty();
        long sets = player.getInstance().getNearbyEntities(player.getPosition(), 30).stream()
                .filter(entity -> entity instanceof SkyBlockPlayer other && other.getArmorSet() == ArmorSetRegistry.ZOMBIE_SOLDIER)
                .count();
        return baseStatistic(DEFENSE, 30 * sets);
    }
}
