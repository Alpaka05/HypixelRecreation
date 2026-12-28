package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.StringUtility;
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

import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.INTELLIGENCE;

public final class MagmaAbsorbEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Absorb"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Every <a>10 <7>Magma Cubes killed gives",
                "the wearer <c>+1❤ Health <7>and <b>✎",
                "<b>Intelligence <7>while wearing the set.",
                "<7>Max <a>200 <7>each.");
    }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        if (item.getAttributeHandler().getPotentialType() != ItemType.ARMOR_OF_MAGMA_CHESTPLATE) return getDescription(context);
        int kills = item.getAttributeHandler().getPieceBonusProgress();
        List<String> description = new ArrayList<>(getDescription(context));
        description.add("<7>Magma Cubes Killed: <b>" + StringUtility.commaify(kills));
        description.add("<7>Bonus HP: <c>" + bonus(kills));
        description.add("<7>Bonus Intelligence: <b>" + bonus(kills));
        return description;
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        double bonus = bonus(ArmorSetPieces.progress(context, ItemType.ARMOR_OF_MAGMA_CHESTPLATE));
        return ItemStatistics.builder().withBase(HEALTH, bonus).withBase(INTELLIGENCE, bonus).build();
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (mob.getEntityType() == EntityType.MAGMA_CUBE) {
            ArmorSetPieces.addProgress(context, PlayerItemOrigin.CHESTPLATE, Integer.MAX_VALUE);
        }
    }

    private static int bonus(int kills) {
        return Math.min(200, kills / 10);
    }
}
