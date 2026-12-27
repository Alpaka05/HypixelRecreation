package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionCaveSpider extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_cave_spider",
            new MobLootTable.Drop(ItemType.SPIDER_EYE, 1, 100, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.STRING, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionCaveSpider() {
        super(EntityType.CAVE_SPIDER, "Cave Spider", List.of(MobType.ARTHROPOD), LOOT_TABLE);
    }
}
