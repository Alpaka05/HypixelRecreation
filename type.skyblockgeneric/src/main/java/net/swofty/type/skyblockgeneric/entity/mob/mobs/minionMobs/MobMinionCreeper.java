package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionCreeper extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_creeper",
            new MobLootTable.Drop(ItemType.GUNPOWDER, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionCreeper() {
        super(EntityType.CREEPER, "Creeper", List.of(MobType.CUBIC), LOOT_TABLE);
    }
}
