package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class RekindledEmberRekindleEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Rekindle"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Increase all of your outgoing",
                "burning damage by <red>" + (int) context.tierValue(200, 200, 400, 600) + "%</red>. For each",
                "second you are on fire additionally",
                "increase all burning damage by <red>" + context.tierValue(1.2, 1.2, 2.5, 5) + "%</red>",
                "up to <red>" + (int) context.tierValue(50, 50, 100, 200) + "%</red>. When wearing 2 or more",
                "armor pieces of this set, melee",
                "attacks from ignited mobs will set you",
                "on fire!"
        );
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }
}
