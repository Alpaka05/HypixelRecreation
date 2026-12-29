package net.swofty.type.skyblockgeneric.levels.causes;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;

/** Marks an accessory as found. Its SkyBlock XP comes with the Magical Power it adds to the bag. */
public class NewAccessoryLevelCause extends SkyBlockLevelCauseAbstr {
    public ItemType itemTypeLinker;

    public NewAccessoryLevelCause(ItemType itemTypeLinker) {
        this.itemTypeLinker = itemTypeLinker;
    }

    @Override
    public double xpReward() {
        return 0;
    }
}
