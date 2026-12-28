package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MAGIC_FIND;

public final class CrownOfGreedIndulgenceEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Indulgence"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gain <a>2x <6>Coins <7>from <e>Griffin Burrows <7>and",
                "<sbstat:magic_find:+5> <7>on <2>Mythological <7>mobs,",
                "but you take <c>1.25x <7>damage from them.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, LivingEntity enemy) {
        return isMythological(enemy) ? baseStatistic(MAGIC_FIND, 5) : ItemStatistics.empty();
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return isMythological(mob) ? damage * 1.25F : damage;
    }

    private static boolean isMythological(LivingEntity enemy) {
        return enemy instanceof SkyBlockMob mob && mob.getMobTypes().contains(MobType.MYTHOLOGICAL);
    }
}
