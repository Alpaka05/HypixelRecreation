package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;

public class MobMinionGhast extends HostileMinionMob {
    private static final MobLootTable LOOT_TABLE = new MobLootTable("minion_ghast",
            new MobLootTable.Drop(ItemType.GHAST_TEAR, 1, 100, BestiaryDropRarity.COMMON));

    public MobMinionGhast() {
        super(EntityType.GHAST, "Ghast", List.of(MobType.INFERNAL), LOOT_TABLE);
        setNoGravity(true);
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of();
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of();
    }
}
