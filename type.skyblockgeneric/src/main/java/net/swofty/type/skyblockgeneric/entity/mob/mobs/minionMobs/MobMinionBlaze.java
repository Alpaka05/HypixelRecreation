package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionBlaze extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_blaze",
            new MobLootTable.Drop(ItemType.BLAZE_ROD, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionBlaze() {
        super(EntityType.BLAZE, "Blaze", List.of(MobType.INFERNAL), LOOT_TABLE);
    }
}
