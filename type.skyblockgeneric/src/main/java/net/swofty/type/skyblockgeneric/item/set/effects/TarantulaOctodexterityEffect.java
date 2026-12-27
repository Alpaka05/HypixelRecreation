package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;

import java.util.List;

public final class TarantulaOctodexterityEffect extends OctodexterityEffect {
    public TarantulaOctodexterityEffect() {
        super(4);
    }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Every 4th strike, deal <red>+100%</red> damage and apply <dark_green>Venom</dark_green> reducing healing by <dark_green>40%</dark_green> for <green>4</green> seconds.");
    }

    @Override
    protected double damageBonus(int wornPieces) { return 1; }

    @Override
    protected double healingReduction(int wornPieces) { return 0.4; }
}
