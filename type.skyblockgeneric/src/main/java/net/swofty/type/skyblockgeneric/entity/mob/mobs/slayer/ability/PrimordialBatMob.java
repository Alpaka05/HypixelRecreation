package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** One bat of the Broodfather's Bat Barrage. Floats around the quest owner and shrugs off magic. */
final class PrimordialBatMob extends SkyBlockMob {
    private static final int DRIFT_TICKS = 20;
    private static final double DRIFT_SPEED = 2.5;

    private final UUID ownerUuid;
    private final boolean tierFive;
    private int age;

    PrimordialBatMob(UUID ownerUuid, boolean tierFive) {
        super(EntityType.BAT, false);
        this.ownerUuid = ownerUuid;
        this.tierFive = tierFive;
        initializeMob();
        setNoGravity(true);
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        Player owner = getInstance() == null ? null : getInstance().getPlayerByUuid(ownerUuid);
        if (owner == null || age++ % DRIFT_TICKS != 0) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Vec drift = owner.getPosition()
            .add(random.nextDouble(-4, 4), random.nextDouble(1, 4), random.nextDouble(-4, 4))
            .sub(getPosition()).asVec();
        setVelocity(drift.isZero() ? Vec.ZERO : drift.normalize().mul(DRIFT_SPEED));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        return !damage.getType().equals(DamageType.MAGIC) && super.damage(damage);
    }

    @Override public boolean hasCollision() { return false; }
    @Override public String getDisplayName() { return "Primordial Bat"; }
    @Override public Integer getLevel() { return tierFive ? 109 : 80; }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
    @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 1000L; }
    @Override public OtherLoot getOtherLoot() { return tierFive ? new OtherLoot(163, 36, 119) : new OtherLoot(120, 26, 88); }
    @Override public List<MobType> getMobTypes() { return List.of(MobType.ANIMAL, MobType.AIRBORNE); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, tierFive ? 500_000D : 100_000D)
            .withBase(ItemStatistic.DAMAGE, 250D)
            .withBase(ItemStatistic.SPEED, 100D)
            .build();
    }
}
