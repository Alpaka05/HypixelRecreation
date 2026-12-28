package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetPieces;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;

import java.util.ArrayList;
import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_DAMAGE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class SkeletorEffect extends ArmorSetEffect {
    private static final int MAXIMUM_KILLS = 500;

    @Override
    public String getName() { return "Skeletor"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <sbstat:strength:+1> and <sbstat:critical_damage:+1>",
                "for every <a>10 <7>Skeletor kills");
    }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        if (item.getAttributeHandler().getPotentialType() != ItemType.SKELETOR_CHESTPLATE) return getDescription(context);
        int kills = item.getAttributeHandler().getPieceBonusProgress();
        List<String> description = new ArrayList<>(getDescription(context));
        description.add("<7>Skeletor Kills: <b>" + kills);
        description.add("<7>Bonus Strength: <c>" + kills / 10);
        description.add("<7>Bonus Critical Damage: <9>" + kills / 10);
        return description;
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        double bonus = ArmorSetPieces.progress(context, ItemType.SKELETOR_CHESTPLATE) / 10;
        return ItemStatistics.builder().withBase(STRENGTH, bonus).withBase(CRITICAL_DAMAGE, bonus).build();
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (mob.getDisplayName().contains("Skeletor")) {
            ArmorSetPieces.addProgress(context, PlayerItemOrigin.CHESTPLATE, MAXIMUM_KILLS);
        }
    }
}
