package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class BonzoMaskClowninAroundEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Clownin' Around"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Instead of dying, gain <c>damage",
                "<7>immunity and <sbstat:strength:+20> for <a>3s",
                "and fully replenish your health. The",
                "cooldown and Strength bonus you",
                "receive improve based on your",
                "<a>Dungeoneering Skill <7>level. This ability",
                "only works while in <c>The Catacombs<7>!",
                "<8>Cooldown: <a>360s");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }
}
