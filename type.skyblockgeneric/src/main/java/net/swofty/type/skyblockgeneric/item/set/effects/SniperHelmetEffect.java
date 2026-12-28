package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class SniperHelmetEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases the damage your arrows",
                "deal by <c>1% <7>for every <a>2 <7>blocks",
                "traveled above <a>20 <7>blocks.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public double getArrowDamageMultiplier(ArmorSetContext context, SkyBlockMob mob) {
        return multiplier(context.player().getPosition().distance(mob.getPosition()));
    }

    static double multiplier(double distance) {
        return 1 + Math.floor(Math.max(0, distance - 20) / 2) / 100;
    }
}
