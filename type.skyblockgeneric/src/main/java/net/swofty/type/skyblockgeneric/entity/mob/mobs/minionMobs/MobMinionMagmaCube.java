package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionMagmaCube extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_magma_cube",
            new MobLootTable.Drop(ItemType.MAGMA_CREAM, 1, 100, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.MAGMA_CREAM, 1, 50, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.MAGMA_CREAM, 1, 50, BestiaryDropRarity.COMMON));

    public MobMinionMagmaCube() {
        super(EntityType.MAGMA_CUBE, "Magma Cube", List.of(MobType.CUBIC), LOOT_TABLE);
    }
}
