package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.ClosestEntityRegionTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FireballBurstGoal;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** One of the three blazes attacking Elle at the start of her quest. They hover in place and never respawn. */
public class MobElleBlaze extends SkyBlockMob {
    private static final SkyBlockLootTable LOOT_TABLE = new MobLootTable("INTRO_BLAZE_50",
            new MobLootTable.Drop(ItemType.BLAZE_ROD, 1, 100, BestiaryDropRarity.COMMON));

    public MobElleBlaze() {
        super(EntityType.BLAZE);
    }

    @Override
    public void onInit() {
        setNoGravity(true);
    }

    @Override
    public String getDisplayName() {
        return "Blaze";
    }

    @Override
    public Integer getLevel() {
        return 44;
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new FireballBurstGoal(this, 16, 3, 6, 60, 0.9));
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(
                new LastEntityDamagerTarget(this, 16),
                new ClosestEntityRegionTarget(this, 12, entity -> entity instanceof SkyBlockPlayer, RegionType.STRONGHOLD)
        );
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, 100_000D)
                .withBase(ItemStatistic.DAMAGE, 20D)
                .withBase(ItemStatistic.SPEED, 100D)
                .build();
    }

    @Override
    public SkyBlockLootTable getLootTable() {
        return LOOT_TABLE;
    }

    @Override
    public SkillCategories getSkillCategory() {
        return SkillCategories.COMBAT;
    }

    @Override
    public long damageCooldown() {
        return 500;
    }

    @Override
    public OtherLoot getOtherLoot() {
        return new OtherLoot(66, 14, 48);
    }

    @Override
    public List<MobType> getMobTypes() {
        return List.of(MobType.INFERNAL);
    }
}
