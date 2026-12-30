package net.swofty.type.dungeon.entity;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.kyori.adventure.key.Key;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.goal.RangedAttackGoal;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Every hostile creature of a dungeon run. What its death means is decided by the run through {@code onDeath}. */
public class CatacombsMob extends BestiaryMob {
    public enum Behaviour {
        MELEE,
        BOW,
        PASSIVE
    }

    private static final SkyBlockLootTable BAT_LOOT = new SkyBlockLootTable(Key.key("skyblock", "mob/catacombs_bat")) {
        @Override
        public @NonNull List<LootRecord> getLootTable() {
            return List.of(new LootRecord(ItemType.BEATING_HEART, 1, 1, BestiaryDropRarity.RARE));
        }

        @Override
        public @NonNull CalculationMode getCalculationMode() {
            return CalculationMode.CALCULATE_INDIVIDUAL;
        }
    };
    private static final double EQUIPMENT_DROP_CHANCE = 2.5;
    private static final double DISTANCE_BEHIND = 1.5;

    @Getter
    private final CatacombsGame game;
    private final Stats stats;
    private final String name;
    private final Behaviour behaviour;
    private final Runnable onDeath;
    private final AtomicBoolean dead = new AtomicBoolean();
    @Setter
    private volatile boolean invulnerable;
    private volatile double damageOverride = -1;

    public CatacombsMob(CatacombsGame game, EntityType type, Stats stats, String name, Behaviour behaviour, Runnable onDeath) {
        super(type, false);
        this.game = game;
        this.stats = stats;
        this.name = name;
        this.behaviour = behaviour;
        this.onDeath = onDeath;
        initializeMob();
        if (behaviour == Behaviour.BOW) setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.of(Material.BOW));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (invulnerable || dead.get()) return false;
        if (damage.getAttacker() instanceof DungeonPlayer player && player.isGhost() && !canBeHitByGhosts()) return false;
        float before = getHealth();
        boolean applied = super.damage(damage);
        if (applied && damage.getAttacker() instanceof DungeonPlayer player) {
            game.recordDamage(player, Math.max(0, before - getHealth()));
        }
        return applied;
    }

    protected boolean canBeHitByGhosts() {
        return false;
    }

    public void heal(double amount) {
        setHealth((float) Math.min(getAttributeValue(Attribute.MAX_HEALTH), getHealth() + amount * getHealingMultiplier()));
        updateCustomName(buildNameTag());
    }

    /** Hits a player for a different amount than the melee damage, through the usual defense calculation. */
    public void attackFor(DungeonPlayer player, double amount) {
        damageOverride = amount;
        try {
            PlayerActionDamagedAttacked.damagePlayer(this, player, false);
        } finally {
            damageOverride = -1;
        }
    }

    @Override
    public void kill() {
        if (!dead.compareAndSet(false, true)) return;
        super.kill();
        onDeath.run();
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return switch (behaviour) {
            case MELEE -> List.of(new VanillaMeleeAttackGoal(this, 1.8, 20, TimeUnit.SERVER_TICK), new VanillaRandomStrollGoal(this, 6));
            case BOW -> List.of(new RangedAttackGoal(this, 30, 16, 8, false, 1, 0.1, TimeUnit.SERVER_TICK), new VanillaRandomStrollGoal(this, 6));
            case PASSIVE -> List.of();
        };
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return behaviour == Behaviour.PASSIVE ? List.of() : List.of(new ClosestEntityTarget(this, 16D, this::canTarget));
    }

    protected final boolean canTarget(Entity entity) {
        return entity instanceof DungeonPlayer player && !player.isGhost()
                && Math.abs(player.getPosition().y() - getPosition().y()) < 8 && game.sameRoom(this, player);
    }

    /** The players it can attack within a range, closest first. */
    protected final List<DungeonPlayer> targetsWithin(double range) {
        return getInstance().getNearbyEntities(getPosition(), range).stream()
                .filter(this::canTarget)
                .map(DungeonPlayer.class::cast)
                .sorted(Comparator.comparingDouble(player -> player.getDistanceSquared(this)))
                .toList();
    }

    protected final void teleportBehind(DungeonPlayer player) {
        Pos position = player.getPosition();
        Pos behind = position.sub(position.withPitch(0).direction().mul(DISTANCE_BEHIND));
        if (getInstance().getBlock(behind).solid() || getInstance().getBlock(behind.add(0, 1, 0)).solid()) return;
        getVanillaNavigator().stop();
        teleport(behind);
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, (double) stats.health())
                .withBase(ItemStatistic.DAMAGE, damageOverride < 0 ? stats.damage() : damageOverride)
                .withBase(ItemStatistic.DEFENSE, (double) stats.defense())
                .withBase(ItemStatistic.SPEED, 100D)
                .build();
    }

    /** The private island has a Bat family of its own. */
    @Override public String getMobID() { return getEntityType() == EntityType.BAT ? "DUNGEON_SECRET_BAT" : stats.id(); }
    @Override public String getDisplayName() { return name; }
    @Override public Integer getLevel() { return stats.level(); }

    @Override
    public @Nullable SkyBlockLootTable getLootTable() {
        if (getEntityType() == EntityType.BAT) return BAT_LOOT;
        return switch (stats.id()) {
            case "ZOMBIE_GRUNT" -> equipmentDrops(ItemType.ROTTEN_HELMET, ItemType.ROTTEN_CHESTPLATE,
                    ItemType.ROTTEN_LEGGINGS, ItemType.ROTTEN_BOOTS);
            case "ZOMBIE_SOLDIER" -> equipmentDrops(ItemType.ZOMBIE_SOLDIER_HELMET, ItemType.ZOMBIE_SOLDIER_CHESTPLATE,
                    ItemType.ZOMBIE_SOLDIER_LEGGINGS, ItemType.ZOMBIE_SOLDIER_BOOTS, ItemType.ZOMBIE_SOLDIER_CUTLASS);
            case "SKELETON_GRUNT" -> equipmentDrops(ItemType.SKELETON_GRUNT_HELMET, ItemType.SKELETON_GRUNT_CHESTPLATE,
                    ItemType.SKELETON_GRUNT_LEGGINGS, ItemType.SKELETON_GRUNT_BOOTS);
            case "SKELETON_SOLDIER" -> equipmentDrops(ItemType.SKELETON_SOLDIER_HELMET, ItemType.SKELETON_SOLDIER_CHESTPLATE,
                    ItemType.SKELETON_SOLDIER_LEGGINGS, ItemType.SKELETON_SOLDIER_BOOTS);
            case "SKELETON_MASTER" -> equipmentDrops(ItemType.SKELETON_MASTER_HELMET, ItemType.SKELETON_MASTER_CHESTPLATE,
                    ItemType.SKELETON_MASTER_LEGGINGS, ItemType.SKELETON_MASTER_BOOTS, ItemType.MACHINE_GUN_BOW);
            case "CRYPT_SOULEATER" -> equipmentDrops(ItemType.CRYPT_BOW);
            case "SHADOW_ASSASSIN" -> equipmentDrops(ItemType.SILENT_DEATH);
            case "ANGRY_ARCHAEOLOGIST" -> MobLootTable.withPools(stats.id(), MobLootTable.Pool.independent("atom",
                    new MobLootTable.Drop(ItemType.DIAMOND_ATOM, 1, 0.1, BestiaryDropRarity.RARE)), essence(ItemType.DIAMOND_ESSENCE));
            default -> null;
        };
    }

    protected static MobLootTable.Pool essence(ItemType essence) {
        return MobLootTable.Pool.independent("essence",
                new MobLootTable.Drop(essence, 3, 100, BestiaryDropRarity.COMMON),
                new MobLootTable.Drop(essence, 1, 70, BestiaryDropRarity.COMMON),
                new MobLootTable.Drop(essence, 1, 50, BestiaryDropRarity.COMMON));
    }

    private SkyBlockLootTable equipmentDrops(ItemType... pieces) {
        return MobLootTable.withPools(stats.id(), MobLootTable.Pool.independent("equipment", Arrays.stream(pieces)
                .map(piece -> new MobLootTable.Drop(piece, 1, EQUIPMENT_DROP_CHANCE, BestiaryDropRarity.RARE))
                .toArray(MobLootTable.Drop[]::new)));
    }

    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(stats.combatXp(), stats.coins(), stats.xpOrbs()); }

    @Override
    public List<MobType> getMobTypes() {
        return List.of(behaviour == Behaviour.BOW ? MobType.SKELETAL : MobType.UNDEAD);
    }
}
