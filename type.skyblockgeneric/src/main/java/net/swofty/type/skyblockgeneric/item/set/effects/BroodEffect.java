package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

/** Applied by {@link net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear#petStatMultiplier}. */
public final class BroodEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Brood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases the base stats of the Tarantula Pet by <green>50%</green>.");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.TARANTULA_LEGGINGS); }
}
