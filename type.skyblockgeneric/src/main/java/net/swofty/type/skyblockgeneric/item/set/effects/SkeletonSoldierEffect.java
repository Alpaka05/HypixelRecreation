package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class SkeletonSoldierEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Skeleton Soldier"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increase the damage you deal with",
                "arrows by an extra <c>25%<7>.");
    }

    @Override
    public double getArrowDamageMultiplier(ArmorSetContext context, SkyBlockMob mob) {
        return 1.25;
    }
}
