package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class MaxorArrowDamageEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases your arrow damage by <c>5%<7>.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public double getArrowDamageMultiplier(ArmorSetContext context, SkyBlockMob mob) {
        return 1 + 0.05 * context.wornPieces();
    }
}
