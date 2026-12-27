package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import java.util.List;
import java.util.UUID;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.timer.Task;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability.SlayerBossAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability.SlayerBossAbilityFactory;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.Nullable;

public final class SlayerBossMob extends SkyBlockMob {
    private static final ThreadLocal<SlayerBossProfile> IN_CONSTRUCTION = new ThreadLocal<>();
    private static final ThreadLocal<String> OWNER_NAME_IN_CONSTRUCTION = new ThreadLocal<>();

    private final SlayerBossProfile profile;
    private final UUID ownerUuid;
    private final String ownerName;
    private long lastTimerUpdate;
    /** What the boss has turned into mid-fight, e.g. the Conjoined Brood. */
    private volatile @Nullable Form form;
    /** While frozen (Inferno Demonlord mid-split) the boss neither moves nor attacks. */
    private volatile boolean frozen;
    private final SlayerBossAbility ability;
    private final List<Task> abilityTasks = new java.util.concurrent.CopyOnWriteArrayList<>();

    private SlayerBossMob(UUID ownerUuid, String ownerName, SlayerBossProfile profile) {
        super(profile.entityType());
        this.ownerUuid = ownerUuid;
        this.ownerName = ownerName;
        this.profile = profile;
        this.ability = SlayerBossAbilityFactory.create(profile.type());
    }

    public static SlayerBossMob create(UUID ownerUuid, String ownerName, SlayerBossProfile profile) {
        IN_CONSTRUCTION.set(profile);
        OWNER_NAME_IN_CONSTRUCTION.set(ownerName);
        try {
            return new SlayerBossMob(ownerUuid, ownerName, profile);
        } finally {
            IN_CONSTRUCTION.remove();
            OWNER_NAME_IN_CONSTRUCTION.remove();
        }
    }

    public String getOwnerName() {
        return ownerName != null ? ownerName : OWNER_NAME_IN_CONSTRUCTION.get();
    }

    /**
     * Hypixel's boss tag: {@code [Lv436] ☠ Inferno Demonlord I 2.5M/2.5M❤}. SkyHanni's slayer name
     * filter, Skyblocker and AlpakaAddons find a boss by the ☠, the boss name and the tier after it;
     * Skyblocker treats a tag ending in {@code  0❤} as a dead boss.
     */
    @Override
    public Text buildNameTag() {
        SlayerBossProfile live = live();
        if (form != null) {
            return Text.of("<8>[<7>Lv{}<8>] <c>☠ <b>{} <a>{}<f>/<a>{}<c>❤",
                form.level(), form.displayName(), SlayerFormat.health(getHealth()), SlayerFormat.health(form.health()));
        }
        return Text.of("<8>[<7>Lv{}<8>] <c>☠ <b>{} " + live.tier().tier().colourTag() + "{} <a>{}<f>/<a>{}<c>❤",
            live.tier().bossLevel(),
            live.type().displayName(),
            live.tier().tier().numeral(),
            SlayerFormat.health(getHealth()),
            SlayerFormat.health(live.tier().bossHealth()));
    }

    /**
     * Above the name, bottom to top: the time left, whose boss it is (entity ids + 2 and + 3; SkyHanni
     * reads the owner from the name stand's id + 2), and for the Inferno Demonlord its Hellion Shield
     * line ({@code ASHEN ♨8}, {@code IMMUNE}) on top.
     */
    @Override
    protected List<Text> getExtraNameTagLines() {
        Text timer = Text.of("<c>{}", SlayerFormat.timer(live().tier().timeLimitSeconds() * 1000L));
        Text owner = Text.of("<8>{}'s <c><l>SLAYER BOSS", getOwnerName());
        if (live().type() == net.swofty.type.skyblockgeneric.slayer.SlayerType.INFERNO_DEMONLORD) {
            return List.of(timer, owner, Text.literal(""));
        }
        return List.of(timer, owner);
    }

    /** The Hellion Shield / IMMUNE line of an Inferno Demonlord. */
    public void setShieldLine(Text text) {
        setExtraNameTagLine(2, text);
    }

    /** Turns the boss into its next form at full health. */
    public void transform(Form next) {
        form = next;
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(next.health());
        setHealth((float) next.health());
        updateCustomName(buildNameTag());
    }

    /** Sven Packmaster hurts through Maul and his abilities only, not by touching his target. */
    @Override
    public void attack(Entity target, boolean swingHand) {
        if (live().type() != SlayerType.SVEN_PACKMASTER) {
            super.attack(target, swingHand);
        }
    }

    public boolean isFrozen() {
        return frozen;
    }

    /** Stops the boss in place (no AI, no pathing), e.g. while its demons fight. */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
        if (frozen) {
            getVanillaNavigator().stop();
            setVelocity(net.minestom.server.coordinate.Vec.ZERO);
        }
    }

    @Override
    public void aiTick(long time) {
        if (!frozen) {
            super.aiTick(time);
        }
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (time - lastTimerUpdate >= 250) {
            lastTimerUpdate = time;
            long left = SlayerService.bossTimeLeft(ownerUuid);
            if (left >= 0) {
                setExtraNameTagLine(0, Text.of("<c>{}", SlayerFormat.timer(left)));
            }
        }
    }

    /** Takes the boss away without a kill (quest failed, cancelled, owner gone). */
    public void despawnBoss() {
        ability.onDeath(this);
        abilityTasks.forEach(Task::cancel);
        abilityTasks.clear();
        despawnQuietly();
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public SlayerBossProfile getProfile() {
        return live();
    }

    public SlayerBossAbility getAbility() {
        return ability;
    }

    public void trackAbilityTask(Task task) {
        abilityTasks.removeIf(finished -> !finished.isAlive());
        abilityTasks.add(task);
    }

    @Override public String getDisplayName() { return form != null ? form.displayName() : live().displayName(); }
    @Override public Integer getLevel() { return form != null ? form.level() : live().tier().bossLevel(); }

    @Override
    public List<MobType> getMobTypes() {
        SlayerBossProfile live = live();
        return live.type() == SlayerType.SVEN_PACKMASTER && live.tier().tier() == SlayerTier.V
            ? List.of(MobType.ANIMAL, MobType.ARCANE)
            : live.mobTypes();
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        if (form == null) {
            return live().asBaseStatistics();
        }
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, form.health())
            .withBase(ItemStatistic.DAMAGE, form.damage())
            .withBase(ItemStatistic.SPEED, live().tier().bossSpeed())
            .build();
    }

    @Override public OtherLoot getOtherLoot() { return live().asOtherLoot(); }
    @Override public long damageCooldown() { return 500L; }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return live().asLootTable(); }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        // The Broodfather's damage is listed per second, so it bites once a second.
        return live().type() == SlayerType.TARANTULA_BROODFATHER
            ? SlayerBossBehaviour.goals(this, 20)
            : SlayerBossBehaviour.goals(this);
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return SlayerBossBehaviour.targets(this);
    }

    @Override
    public void onSpawn() {
        ability.onSpawn(this);
    }

    @Override
    public boolean damage(@org.jetbrains.annotations.NotNull Damage damage) {
        float amount = damage.getAmount();
        float modified = ability.modifyIncomingDamage(this, damage, amount);
        if (modified <= 0F) {
            return false;
        }

        Damage applied = modified == amount
            ? damage
            : new Damage(damage.getType(), damage.getSource(), damage.getAttacker(), damage.getSourcePosition(), modified);
        boolean result = super.damage(applied);
        ability.onDamaged(this, applied, modified);
        return result;
    }

    @Override
    public void kill() {
        ability.onDeath(this);
        abilityTasks.forEach(Task::cancel);
        abilityTasks.clear();
        super.kill();
    }

    private SlayerBossProfile live() {
        return profile != null ? profile : IN_CONSTRUCTION.get();
    }

    public record Form(String displayName, int level, double health, double damage) {
    }
}
