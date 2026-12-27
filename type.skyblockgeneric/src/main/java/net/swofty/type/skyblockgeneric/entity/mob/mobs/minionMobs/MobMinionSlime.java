package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionSlime extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_slime",
            new MobLootTable.Drop(ItemType.SLIME_BALL, 1, 100, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.SLIME_BALL, 1, 50, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.SLIME_BALL, 1, 50, BestiaryDropRarity.COMMON));

    public MobMinionSlime() {
        super(EntityType.SLIME, "Slime", List.of(MobType.CUBIC), LOOT_TABLE);
    }
}
