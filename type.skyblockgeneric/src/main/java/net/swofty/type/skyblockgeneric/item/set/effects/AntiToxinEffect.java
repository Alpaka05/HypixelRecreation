package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

/** Applied by {@link net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear#vitalityLossMultiplier}. */
public final class AntiToxinEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Anti-Toxin"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Tarantula Broodfather's Vitality reduction is <green>25%</green> less effective against you.");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.TARANTULA_CHESTPLATE); }
}
