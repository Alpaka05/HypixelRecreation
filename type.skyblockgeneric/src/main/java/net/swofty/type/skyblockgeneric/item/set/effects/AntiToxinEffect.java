package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

/** Applied by {@link net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear#vitalityLossMultiplier}. */
public class AntiToxinEffect extends ArmorSetEffect {
    private final ItemType piece;
    private final int percent;

    public AntiToxinEffect() {
        this(ItemType.TARANTULA_CHESTPLATE, 25);
    }

    protected AntiToxinEffect(ItemType piece, int percent) {
        this.piece = piece;
        this.percent = percent;
    }

    @Override
    public String getName() { return "Anti-Toxin"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.EXTRA; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Tarantula Broodfather's <4>Vitality",
                "<7>reduction is <a>" + percent + "% <7>less effective",
                "against you.");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(piece); }
}
