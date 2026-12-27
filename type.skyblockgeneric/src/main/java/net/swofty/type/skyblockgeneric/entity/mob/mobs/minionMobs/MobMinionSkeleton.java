package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionSkeleton extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_skeleton",
            new MobLootTable.Drop(ItemType.BONE, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionSkeleton() {
        super(EntityType.SKELETON, "Skeleton", List.of(MobType.SKELETAL), LOOT_TABLE);
    }
}
