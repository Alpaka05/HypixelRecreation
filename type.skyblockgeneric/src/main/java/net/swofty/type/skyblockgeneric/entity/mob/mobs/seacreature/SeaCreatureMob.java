package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import java.util.List;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.Nullable;

/**
 * A sea creature is fully described by a {@link SeaCreatureProfile} — one
 * concrete class drives every variant. The thread-local handoff
 * ({@link #IN_CONSTRUCTION}) is the standard workaround for SkyBlockMob's
 * super-constructor calling abstract accessors before subclass field
 * assignment happens; without it those accessors would NPE on the profile
 * field. Once super() returns the field is set and future calls hit the
 * fast path.
 */
public final class SeaCreatureMob extends SkyBlockMob {

    private static final ThreadLocal<SeaCreatureProfile> IN_CONSTRUCTION = new ThreadLocal<>();

    private static final double LAVA_SWIM_SPEED = 5;
    private static final double LAVA_RISE_SPEED = 6;

    private final SeaCreatureProfile profile;
    private final SeaCreatureAbility ability;

    private SeaCreatureMob(SeaCreatureProfile profile) {
        super(profile.entityType());
        this.profile = profile;
        this.ability = profile.ability().get();
    }

    public static SeaCreatureMob create(SeaCreatureProfile profile) {
        IN_CONSTRUCTION.set(profile);
        try {
            return new SeaCreatureMob(profile);
        } finally {
            IN_CONSTRUCTION.remove();
        }
    }

    public String getSeaCreatureId() {
        return live().id();
    }

    public SeaCreatureProfile getProfile() {
        return live();
    }

    @Override public String getDisplayName() { return live().displayName(); }
    @Override public Integer getLevel() { return live().level(); }
    @Override public List<MobType> getMobTypes() { return live().mobTypes(); }
    @Override public ItemStatistics getBaseStatistics() { return live().asBaseStatistics(); }
    @Override public OtherLoot getOtherLoot() { return live().asOtherLoot(); }
    @Override public long damageCooldown() { return live().damageCooldownMs(); }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return ability.dropsLoot() ? live().lootTable() : null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.FISHING; }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return live().behaviour().goals(this);
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return live().behaviour().targets(this);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (getInstance() == null || isDead()) return;
        swimInLava();
        ability.tick(this);
    }

    /** Lava is impassable for the navigator and has no buoyancy, so creatures reeled out of it would sink out of reach. */
    private void swimInLava() {
        if (!FishingMedium.LAVA.matches(getInstance().getBlock(getPosition()))) return;
        Vec towardsTarget = getTarget() == null ? Vec.ZERO
                : getTarget().getPosition().sub(getPosition()).asVec().withY(0);
        if (!towardsTarget.isZero()) towardsTarget = towardsTarget.normalize().mul(LAVA_SWIM_SPEED);
        setVelocity(towardsTarget.withY(LAVA_RISE_SPEED));
    }

    @Override
    public boolean damage(Damage damage) {
        return !ability.isInvulnerable() && super.damage(damage);
    }

    @Override
    public void kill() {
        ability.onDeath(this);
        super.kill();
    }

    private SeaCreatureProfile live() {
        return profile != null ? profile : IN_CONSTRUCTION.get();
    }
}
