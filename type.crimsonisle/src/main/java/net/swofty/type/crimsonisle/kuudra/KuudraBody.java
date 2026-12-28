package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Kuudra. Like on Hypixel the entity always has 100,000 health points, of which each stands for a tier dependent
 * amount of damage. The last quarter belongs to the lair of the Infernal Tier.
 */
public class KuudraBody extends SkyBlockMob {
    static final float POINTS = 100_000;
    static final float LAIR_POINTS = 25_000;
    /** The Infernal Tier has 240M health left in the lair, 9,600 per point. */
    private static final double INFERNAL_HEALTH_PER_POINT = 9_600;
    private static final int CUBE_SIZE = 30;
    private static final double SUBMERGED_DEPTH = 22;
    private static final double BLOCKS_PER_TICK = 0.6;

    private final KuudraRun run;
    @Getter
    private Pos home;
    @Getter
    private boolean submerged = true;

    KuudraBody(KuudraRun run) {
        super(EntityType.MAGMA_CUBE, false);
        this.run = run;
        this.home = KuudraArena.BODY;
        initializeMob();
        editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(CUBE_SIZE));
        setNoGravity(true);
        setInstance(run.instance(), home.sub(0, SUBMERGED_DEPTH, 0));
    }

    /** Only the Infernal Tier is documented; the lower ones scale like the Omegagma, by the number of the tier. */
    double healthPerPoint() {
        return INFERNAL_HEALTH_PER_POINT * run.getTier().number() / 5;
    }

    void emerge() {
        submerged = false;
    }

    void submerge() {
        submerged = true;
    }

    void moveTo(Pos side) {
        home = side;
        teleport(side.sub(0, SUBMERGED_DEPTH, 0));
    }

    void tickMovement() {
        double target = submerged ? home.y() - SUBMERGED_DEPTH : home.y();
        double missing = target - getPosition().y();
        if (Math.abs(missing) < 0.01) return;
        teleport(home.withY(getPosition().y() + Math.clamp(missing, -BLOCKS_PER_TICK, BLOCKS_PER_TICK)));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (!(damage.getAttacker() instanceof KuudraPlayer player) || player.isGhost()) return false;
        float points = run.weaponDamageToKuudra(player, damage.getAmount());
        return points > 0 && hit(player, damage, points);
    }

    boolean covers(Pos position) {
        double halfWidth = getBoundingBox().width() / 2;
        double height = position.y() - getPosition().y();
        return !submerged && height >= 0 && height <= getBoundingBox().height()
                && Math.abs(position.x() - getPosition().x()) <= halfWidth && Math.abs(position.z() - getPosition().z()) <= halfWidth;
    }

    boolean hit(KuudraPlayer player, Damage cause, float points) {
        return super.damage(new Damage(cause.getType(), null, player, cause.getSourcePosition(), Math.min(points, getHealth() - 1)));
    }

    @Override public void takeKnockback(float strength, double x, double z) { }
    @Override public boolean hasCollision() { return false; }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
    @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
    @Override public String getDisplayName() { return "Kuudra"; }
    @Override public Integer getLevel() { return run.getTier().number() * 100; }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(0, 0, 0); }
    @Override public List<MobType> getMobTypes() { return List.of(MobType.INFERNAL, MobType.CUBIC); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, (double) POINTS).build();
    }
}
