package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A mob a miniboss summons. It goes away with its boss and has no bestiary entry of its own. */
abstract class MinibossSummonMob extends SkyBlockMob {
    private static final ThreadLocal<Stats> IN_CONSTRUCTION = new ThreadLocal<>();

    private final CrimsonMinibossMob boss;
    private final Stats stats;

    protected MinibossSummonMob(CrimsonMinibossMob boss, Stats stats) {
        super(prepare(stats));
        IN_CONSTRUCTION.remove();
        this.boss = boss;
        this.stats = stats;
    }

    /** The mob's constructor reads the stats before this class can store them. */
    private static EntityType prepare(Stats stats) {
        IN_CONSTRUCTION.set(stats);
        return stats.entityType();
    }

    protected Stats stats() {
        return stats != null ? stats : IN_CONSTRUCTION.get();
    }

    protected abstract void summonTick(int tick);

    private int ticks;

    @Override
    public void tick(long time) {
        super.tick(time);
        if (getInstance() == null || isDead() || isRemoved()) return;
        if (boss.isRemoved() || boss.isDead()) {
            despawnQuietly();
            return;
        }
        summonTick(++ticks);
    }

    @Override public String getDisplayName() { return stats().displayName(); }
    @Override public Integer getLevel() { return stats().level(); }
    @Override public List<MobType> getMobTypes() { return stats().mobTypes(); }
    @Override public OtherLoot getOtherLoot() { return stats().otherLoot(); }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500; }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
    @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, stats().health())
                .withBase(ItemStatistic.DAMAGE, stats().damage())
                .withBase(ItemStatistic.SPEED, stats().speed())
                .build();
    }

    @Override
    public @Nullable SkyBlockLootTable getLootTable() {
        if (!stats().dropsDye()) return null;
        return new MobLootTable(stats().mobId(),
                new MobLootTable.Drop(ItemType.CYCLAMEN_DYE, 1, 0.00008, BestiaryDropRarity.RNGESUS));
    }

    record Stats(String displayName, String mobId, EntityType entityType, int level, double health, double damage,
                 double speed, OtherLoot otherLoot, boolean dropsDye, List<MobType> mobTypes) {
    }
}
