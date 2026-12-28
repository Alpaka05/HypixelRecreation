package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

/** Applied by {@link net.swofty.type.skyblockgeneric.user.SkyBlockPlayer#getAndConsumeArrow}. */
public final class SkeletonMasterQuiverEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Your bows don't consume arrows.");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.SKELETON_MASTER_CHESTPLATE); }
}
