package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** One of Kuudra's minions. What it does besides walking and hitting is decided by {@link KuudraWaves}. */
@Getter
public class KuudraMob extends BestiaryMob {
    private static final double BLAZE_STRENGTH_PER_HIT = 0.1;
    private static final int EXPERIENCE_ORBS = 100;

    private final KuudraRun run;
    private final KuudraMobType type;
    private final AtomicBoolean killed = new AtomicBoolean();
    private int age;
    private int hitsLanded;

    public KuudraMob(KuudraRun run, KuudraMobType type) {
        super(type.getEntityType(), false);
        this.run = run;
        this.type = type;
        initializeMob();
        int cubeSize = switch (type) {
            case INFERNO_MAGMA_CUBE, MAGMA_FOLLOWER, MAGMA_BACTERIA -> 3;
            case OMEGAGMA -> 10;
            case TENTACLE -> 13;
            default -> 0;
        };
        if (cubeSize > 0) editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(cubeSize));
        if (isStationary()) setNoGravity(true);
    }

    private boolean isStationary() {
        return switch (type) {
            case TENTACLE, DROPSHIP, WITHER_SENTRY, MAGMA_BACTERIA, OMEGAGMA -> true;
            default -> false;
        };
    }

    void age() {
        age++;
    }

    void onHitLanded() {
        hitsLanded++;
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (killed.get()) return false;
        if (damage.getAttacker() instanceof KuudraPlayer player) {
            double multiplier = run.damageMultiplier(player, this, damage.getType());
            if (multiplier <= 0) return false;
            damage.setAmount((float) (damage.getAmount() * multiplier));
            run.sweep(player, this, damage.getAmount());
        }
        return super.damage(damage);
    }

    /** Damage that is final already and triggers nothing further. */
    void damageDirectly(Damage damage) {
        if (!killed.get()) super.damage(damage);
    }

    @Override
    public void kill() {
        if (!killed.compareAndSet(false, true)) return;
        KuudraPlayer killer = getLastDamageSource() != null
                && getLastDamageSource().getAttacker() instanceof KuudraPlayer player ? player : null;
        super.kill();
        run.onMobDeath(this, killer);
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
        if (!isStationary()) super.takeKnockback(strength, x, z);
    }

    @Override
    public boolean hasCollision() {
        return !isStationary();
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        if (isStationary() || type == KuudraMobType.MAGMA_FOLLOWER) return List.of();
        return List.of(new VanillaMeleeAttackGoal(this, 2, 20, TimeUnit.SERVER_TICK), new VanillaRandomStrollGoal(this, 6));
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return getGoalSelectors().isEmpty() ? List.of() : List.of(new ClosestEntityTarget(this, 40D, this::canTarget));
    }

    private boolean canTarget(Entity entity) {
        return entity instanceof KuudraPlayer player && !player.isGhost()
                && Math.abs(player.getPosition().y() - getPosition().y()) < 8;
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        double damage = type.damage(run.getTier());
        if (type == KuudraMobType.WANDERING_BLAZE) damage *= 1 + BLAZE_STRENGTH_PER_HIT * hitsLanded;
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, type.health(run.getTier()))
                .withBase(ItemStatistic.DAMAGE, damage)
                .withBase(ItemStatistic.SPEED, 100D)
                .build();
    }

    @Override public String getMobID() { return type.mobId(); }
    @Override public String getDisplayName() { return type.getDisplayName(); }
    @Override public Integer getLevel() { return run.getTier().number() * 100; }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return type == KuudraMobType.WANDERING_BLAZE ? 0 : 500; }

    @Override
    public OtherLoot getOtherLoot() {
        return new OtherLoot(type.combatXp(run.getTier()), type.coins(run.getTier()), EXPERIENCE_ORBS);
    }

    @Override
    public List<MobType> getMobTypes() {
        return switch (type) {
            case INFERNO_MAGMA_CUBE, MAGMA_FOLLOWER, OMEGAGMA, MAGMA_BACTERIA, TENTACLE -> List.of(MobType.INFERNAL, MobType.CUBIC);
            case WITHER_SENTRY, BLIGHT -> List.of(MobType.INFERNAL, MobType.WITHER);
            default -> List.of(MobType.INFERNAL);
        };
    }
}
