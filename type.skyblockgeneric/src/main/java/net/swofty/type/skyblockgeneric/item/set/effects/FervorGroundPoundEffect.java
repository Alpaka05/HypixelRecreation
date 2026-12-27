package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

/** The lore of the ability that spends the stacks of {@link FervorFervorEffect}, which also performs it. */
public final class FervorGroundPoundEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Ground Pound"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        int pounds = FervorFervorEffect.groundPounds(context.lowestTier());
        return List.of(
                "At <red>10</red> stacks, sneak to reset your stacks and",
                "perform " + (pounds == 1 ? "a <light_purple>Ground Pound</light_purple>"
                        : "<green>" + pounds + "</green> <light_purple>Ground Pounds</light_purple>") + " dealing damage to",
                "mobs within <green>" + FervorFervorEffect.groundPoundRadius(context.lowestTier())
                        + "</green> blocks. (Damage scales with your",
                "EHP, max 25M)."
        );
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }
}
