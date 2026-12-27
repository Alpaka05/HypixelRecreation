package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionEnderman extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_enderman",
            new MobLootTable.Drop(ItemType.ENDER_PEARL, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionEnderman() {
        super(EntityType.ENDERMAN, "Enderman", List.of(MobType.ENDER), LOOT_TABLE);
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(new LastEntityDamagerTarget(this, 16));
    }
}
