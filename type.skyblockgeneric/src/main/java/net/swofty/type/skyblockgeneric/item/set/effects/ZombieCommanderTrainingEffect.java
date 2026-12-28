package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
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

public final class ZombieCommanderTrainingEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Training"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Every <9>50 <7>Zombies killed gives the",
                "wearer <sbstat:health:+5> while wearing",
                "the set. Max 500.");
    }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        if (item.getAttributeHandler().getPotentialType() != ItemType.ZOMBIE_COMMANDER_CHESTPLATE) return getDescription(context);
        int kills = item.getAttributeHandler().getPieceBonusProgress();
        List<String> description = new ArrayList<>(getDescription(context));
        description.add("<7>Zombies Killed: <9>" + kills);
        description.add("<7>Bonus HP: <c>" + bonusHealth(kills));
        return description;
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return baseStatistic(HEALTH, bonusHealth(ArmorSetPieces.progress(context, ItemType.ZOMBIE_COMMANDER_CHESTPLATE)));
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (mob.getEntityType() == EntityType.ZOMBIE) ArmorSetPieces.addProgress(context, PlayerItemOrigin.CHESTPLATE, 5_000);
    }

    private static int bonusHealth(int kills) {
        return Math.min(500, kills / 50 * 5);
    }
}
