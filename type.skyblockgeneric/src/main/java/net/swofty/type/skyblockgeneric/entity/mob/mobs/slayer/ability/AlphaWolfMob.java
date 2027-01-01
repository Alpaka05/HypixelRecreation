package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.animal.tameable.WolfMeta;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * One of Sven Packmaster's Alpha wolves. Each breed keeps to its own movement and attack. On tier V the
 * boss can possess one: it then takes no harm itself, and damage counts towards driving the boss out.
 */
final class AlphaWolfMob extends SkyBlockMob {
    private static final int MOVE_INTERVAL_TICKS = 10;
    private static final double SPEED = 150;

    private final SlayerBossMob boss;
    private final WolfAttacks attacks;
    private final WolfBreed breed;
    private final int tier;
    private final double maxHealth;
    private final Consumer<AlphaWolfMob> onDeath;
    private volatile @Nullable Consumer<Float> possession;
    private volatile boolean resting;
    private volatile boolean stunned;
    private float healthBeforeStun;
    private double orbit = Math.random() * 2 * Math.PI;
    private int age;
    private long busyUntil;

    AlphaWolfMob(SlayerBossMob boss, WolfAttacks attacks, WolfBreed breed, int tier, double maxHealth,
                 Consumer<AlphaWolfMob> onDeath) {
        super(EntityType.WOLF, false);
        this.boss = boss;
        this.attacks = attacks;
        this.breed = breed;
        this.tier = tier;
        this.maxHealth = maxHealth;
        this.onDeath = onDeath;
        initializeMob();
        editEntityMeta(WolfMeta.class, meta -> {
            meta.setVariant(breed.variant());
            meta.setBaby(tier < 5);
            meta.setAngerTime(Long.MAX_VALUE);
        });
    }

    WolfBreed breed() {
        return breed;
    }

    boolean isPossessed() {
        return possession != null;
    }

    /** Hands the wolf to the boss; {@code onDamage} receives every hit until {@link #release()}. */
    void possess(Consumer<Float> onDamage) {
        possession = onDamage;
        double speed = breed == WolfBreed.WARRIOR ? 1.5 : 1;
        getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(SPEED * speed / 400);
        age = 0;
    }

    void release() {
        possession = null;
        getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(SPEED / 400);
    }

    /** A resting wolf neither moves nor attacks. */
    void setResting(boolean resting) {
        this.resting = resting;
        if (resting) {
            getVanillaNavigator().stop();
        }
    }

    /** Knocked out by driving the boss out: down to one health, out of the fight and out of reach until {@link #recover()}. */
    void stun() {
        healthBeforeStun = getHealth();
        stunned = true;
        setHealth(1);
        updateCustomName(buildNameTag());
        setResting(true);
    }

    void recover() {
        if (stunned) {
            stunned = false;
            setHealth(healthBeforeStun);
            updateCustomName(buildNameTag());
        }
        setResting(false);
    }

    boolean isStunned() {
        return stunned;
    }

    /** Leaves movement to an attack for a while. */
    void busyFor(int ticks) {
        busyUntil = System.currentTimeMillis() + ticks * 50L;
        getVanillaNavigator().stop();
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (resting || getInstance() == null
            || !(getInstance().getPlayerByUuid(boss.getOwnerUuid()) instanceof SkyBlockPlayer target)) {
            return;
        }
        age++;
        if (System.currentTimeMillis() < busyUntil) {
            return;
        }
        if (age % MOVE_INTERVAL_TICKS == 0) {
            getVanillaNavigator().pathTo(destination(target));
            lookAt(target);
        }
        if (isPossessed()) {
            if (age >= WolfAttacks.FIRST_POSSESSED_ATTACK_TICKS) {
                age = WolfAttacks.FIRST_POSSESSED_ATTACK_TICKS - attacks.possessed(breed, this, target);
            }
        } else if (age % breed.attackIntervalTicks() == 0) {
            attacks.normal(breed, this, target, breed.damage(tier));
        }
    }

    private Pos destination(SkyBlockPlayer target) {
        Pos at = target.getPosition();
        if (isPossessed() && breed != WolfBreed.RANGER) {
            return at;
        }
        return switch (breed) {
            case WARRIOR, EXPLOSIVE -> {
                orbit += Math.PI / 4;
                yield at.add(Math.cos(orbit) * 2, 0, Math.sin(orbit) * 2);
            }
            case RANGER -> {
                Vec facing = at.direction().withY(0);
                yield facing.isZero() ? at : at.sub(facing.normalize().mul(8));
            }
            case HOWLING -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                yield at.add(random.nextDouble(-5, 5), 0, random.nextDouble(-5, 5));
            }
        };
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (stunned) {
            return false;
        }
        Consumer<Float> possessor = possession;
        if (possessor == null) {
            return super.damage(damage);
        }
        if (breed == WolfBreed.RANGER && damage.getAttacker() != null) {
            Vec away = getPosition().sub(damage.getAttacker().getPosition()).asVec().withY(0);
            if (!away.isZero()) {
                double side = Math.random() < 0.5 ? 8 : -8;
                setVelocity(new Vec(-away.normalize().z() * side, 6, away.normalize().x() * side));
            }
        }
        possessor.accept(damage.getAmount());
        return true;
    }

    @Override
    public void kill() {
        super.kill();
        onDeath.accept(this);
    }

    /** On tier V {@code [Lv512] ☠ Warrior Wolf 8M/8M❤}, {@code 0/8M} while stunned. */
    @Override
    public Text buildNameTag() {
        if (tier < 5) {
            return super.buildNameTag();
        }
        return Text.of("<8>[<7>Lv{}<8>] <c>☠ {} <a>{}<f>/<a>{}<c>❤", getLevel(), breed.displayName(),
            SlayerFormat.health(stunned ? 0 : getHealth()), SlayerFormat.health(maxHealth));
    }

    /** The owner line sits on entity id + 3, where SkyHanni looks for it. */
    @Override
    protected List<Text> getExtraNameTagLines() {
        return tier < 5 ? List.of()
            : List.of(Text.literal(""), Text.of("<8>{}'s <c><l>SLAYER BOSS", boss.getOwnerName()));
    }

    @Override public String getDisplayName() { return breed.displayName(); }
    @Override public Integer getLevel() { return boss.getLevel(); }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
    @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 1000L; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(0, 0, 0); }
    @Override public List<MobType> getMobTypes() { return List.of(MobType.ANIMAL); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, maxHealth)
            .withBase(ItemStatistic.DAMAGE, breed.damage(tier))
            .withBase(ItemStatistic.SPEED, SPEED)
            .build();
    }
}
