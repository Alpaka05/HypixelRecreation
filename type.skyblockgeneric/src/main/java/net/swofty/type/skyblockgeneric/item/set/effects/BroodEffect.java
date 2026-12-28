package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

/** Applied by {@link net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear#petStatMultiplier}. */
public class BroodEffect extends ArmorSetEffect {
    private final ItemType piece;
    private final int percent;

    public BroodEffect() {
        this(ItemType.TARANTULA_LEGGINGS, 50);
    }

    protected BroodEffect(ItemType piece, int percent) {
        this.piece = piece;
        this.percent = percent;
    }

    @Override
    public String getName() { return "Brood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.EXTRA; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases the base stats of the",
                "<6>Tarantula Pet <7>by <a>" + percent + "%<7>.");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(piece); }
}
