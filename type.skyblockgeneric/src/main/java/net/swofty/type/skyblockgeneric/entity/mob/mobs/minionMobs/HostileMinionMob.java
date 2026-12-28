package net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public abstract class HostileMinionMob extends SkyBlockMob {
    private final String displayName;
    private final List<MobType> mobTypes;
    private final SkyBlockLootTable lootTable;

    protected HostileMinionMob(EntityType entityType, String displayName, List<MobType> mobTypes, SkyBlockLootTable lootTable) {
        super(entityType, false);
        this.displayName = displayName;
        this.mobTypes = mobTypes;
        this.lootTable = lootTable;
        initializeMob();
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public Integer getLevel() {
        return 1;
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(
                new VanillaMeleeAttackGoal(this, 1.6, 20, TimeUnit.SERVER_TICK),
                new VanillaRandomStrollGoal(this, 3)
        );
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(
                new LastEntityDamagerTarget(this, 16),
                new ClosestEntityTarget(this, 16, entity -> entity instanceof SkyBlockPlayer player
                        && !AccessoryPassives.isIntimidated(this, player))
        );
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 100D)
                .withBase(ItemStatistic.SPEED, 70D)
                .build();
    }

    @Override
    public SkyBlockLootTable getLootTable() {
        return lootTable;
    }

    @Override
    public SkillCategories getSkillCategory() {
        return SkillCategories.COMBAT;
    }

    @Override
    public long damageCooldown() {
        return 200;
    }

    @Override
    public OtherLoot getOtherLoot() {
        return new OtherLoot(0, 0, 5);
    }

    @Override
    public List<MobType> getMobTypes() {
        return mobTypes;
    }
}
