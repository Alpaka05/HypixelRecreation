package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class NecromancerLordSoulWhisperEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Soul Whisper"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increase the damage of your",
                "necromancer summoned mobs by <c>20%<7>.",
                "Allows the wearer to store and",
                "summon an additional <a>1 <7>souls in their",
                "necromancer weapon.");
    }
}
