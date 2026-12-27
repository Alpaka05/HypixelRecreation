package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import net.kyori.adventure.key.Key;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A slayer mini-boss that turns up while grinding a high-tier quest (Flare Demon on Inferno III+,
 * Kindleheart and Burningsoul Demon on IV). Its kill counts toward the quest; it leaves after 60 s
 * without being hit. Mods spot them by the name ({@code Flare Demon} ...).
 */
public final class SlayerMiniBossMob extends SkyBlockMob {
    private static final ThreadLocal<Kind> IN_CONSTRUCTION = new ThreadLocal<>();
    private static final long IDLE_DESPAWN_MS = 60_000L;

    private final Kind kind;
    private final UUID ownerUuid;
    private long lastHit = System.currentTimeMillis();

    private SlayerMiniBossMob(UUID ownerUuid, Kind kind) {
        super(kind.entityType);
        this.kind = kind;
        this.ownerUuid = ownerUuid;
    }

    public static SlayerMiniBossMob create(UUID ownerUuid, Kind kind) {
        IN_CONSTRUCTION.set(kind);
        try {
            return new SlayerMiniBossMob(ownerUuid, kind);
        } finally {
            IN_CONSTRUCTION.remove();
        }
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public Kind kind() {
        return live();
    }

    @Override
    public Text buildNameTag() {
        return Text.of("<8>[<7>Lv{}<8>] " + live().mobType.getColor() + live().mobType.getNameTagSymbol() + " " + live().colourTag + "<l>{}</l> <a>{}<f>/<a>{}<c>❤",
            live().level, live().displayName, SlayerFormat.health(getHealth()), SlayerFormat.health(live().health));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        lastHit = System.currentTimeMillis();
        return super.damage(damage);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (time - lastHit > IDLE_DESPAWN_MS) {
            despawnQuietly();
        }
    }

    @Override public String getDisplayName() { return live().displayName; }
    @Override public Integer getLevel() { return live().level; }
    @Override public List<MobType> getMobTypes() { return List.of(live().mobType); }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500L; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(live().combatXp, live().coins, live().orbs); }
    @Override public List<GoalSelector> getGoalSelectors() { return SlayerBossBehaviour.goals(this); }
    @Override public List<TargetSelector> getTargetSelectors() { return SlayerBossBehaviour.targets(this); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, live().health)
            .withBase(ItemStatistic.DAMAGE, live().damage)
            .withBase(ItemStatistic.SPEED, 110D)
            .build();
    }

    @Override
    public @Nullable SkyBlockLootTable getLootTable() {
        Kind dropping = live();
        return new SkyBlockLootTable(Key.key("skyblock", "slayer_miniboss/" + getClass().getSimpleName().toLowerCase())) {
            @Override
            public @NonNull List<LootRecord> getLootTable() {
                return List.of(new LootRecord(dropping.token, dropping.tokenAmount, 100, BestiaryDropRarity.COMMON));
            }

            @Override
            public @NotNull CalculationMode getCalculationMode() {
                return CalculationMode.CALCULATE_INDIVIDUAL;
            }
        };
    }

    private Kind live() {
        return kind != null ? kind : IN_CONSTRUCTION.get();
    }

    /** Values from Hypixel after the 2026 mob level rework. */
    public enum Kind {
        FLARE_DEMON("Flare Demon", "<c>", EntityType.BLAZE, 381, 8_750_000, 3_000, 2_857, 1),
        KINDLEHEART_DEMON("Kindleheart Demon", "<c>", EntityType.BLAZE, 456, 17_500_000, 6_000, 3_420, 2),
        BURNINGSOUL_DEMON("Burningsoul Demon", "<4>", EntityType.BLAZE, 522, 35_000_000, 9_000, 3_915, 5),

        TARANTULA_VERMIN("Tarantula Vermin", "<f>", EntityType.SPIDER, 143, 100_000, 600, 643, 429, MobType.ARTHROPOD, ItemType.TARANTULA_WEB, 1),
        TARANTULA_BEAST("Tarantula Beast", "<f>", EntityType.SPIDER, 210, 500_000, 1_000, 1_260, 630, MobType.ARTHROPOD, ItemType.TARANTULA_WEB, 2),
        MUTANT_TARANTULA("Mutant Tarantula", "<c>", EntityType.SPIDER, 251, 750_000, 2_000, 1_506, 753, MobType.ARTHROPOD, ItemType.TARANTULA_WEB, 5),
        PRIMORDIAL_JOCKEY("Primordial Jockey", "<f>", EntityType.SKELETON, 304, 1_750_000, 3_000, 2_280, 912, MobType.ARTHROPOD, ItemType.TARANTULA_WEB, 4),
        PRIMORDIAL_VISCOUNT("Primordial Viscount", "<c>", EntityType.CAVE_SPIDER, 342, 3_000_000, 4_000, 2_565, 1_026, MobType.ARTHROPOD, ItemType.TARANTULA_WEB, 8),

        PACK_ENFORCER("Pack Enforcer", "<f>", EntityType.WOLF, 207, 500_000, 900, 931, 621, MobType.ANIMAL, ItemType.WOLF_TOOTH, 1),
        SVEN_FOLLOWER("Sven Follower", "<f>", EntityType.WOLF, 260, 1_250_000, 1_500, 1_560, 780, MobType.ANIMAL, ItemType.WOLF_TOOTH, 2),
        SVEN_ALPHA("Sven Alpha", "<c>", EntityType.WOLF, 296, 2_000_000, 2_200, 1_776, 888, MobType.ANIMAL, ItemType.WOLF_TOOTH, 5),
        FOLLOWER_SOUL("Follower Soul", "<f>", EntityType.WOLF, 320, 3_000_000, 2_500, 2_400, 960, MobType.ANIMAL, ItemType.WOLF_TOOTH, 4),
        PRIMAL_SOUL("Primal Soul", "<c>", EntityType.WOLF, 396, 10_000_000, 3_500, 2_970, 1_188, MobType.ANIMAL, ItemType.WOLF_TOOTH, 8);

        final String displayName;
        final String colourTag;
        final EntityType entityType;
        final int level;
        final double health;
        final double damage;
        final int combatXp;
        final int coins;
        final int orbs;
        final MobType mobType;
        final ItemType token;
        final int tokenAmount;

        Kind(String displayName, String colourTag, EntityType entityType, int level, double health,
             double damage, int combatXp, int derelictAshe) {
            this(displayName, colourTag, entityType, level, health, damage, combatXp, 0, 0,
                MobType.INFERNAL, ItemType.DERELICT_ASHE, derelictAshe);
        }

        Kind(String displayName, String colourTag, EntityType entityType, int level, double health, double damage,
             int combatXp, int orbs, MobType mobType, ItemType token, int tokenAmount) {
            this(displayName, colourTag, entityType, level, health, damage, combatXp, 1, orbs, mobType, token, tokenAmount);
        }

        Kind(String displayName, String colourTag, EntityType entityType, int level, double health, double damage,
             int combatXp, int coins, int orbs, MobType mobType, ItemType token, int tokenAmount) {
            this.displayName = displayName;
            this.colourTag = colourTag;
            this.entityType = entityType;
            this.level = level;
            this.health = health;
            this.damage = damage;
            this.combatXp = combatXp;
            this.coins = coins;
            this.orbs = orbs;
            this.mobType = mobType;
            this.token = token;
            this.tokenAmount = tokenAmount;
        }

        public String displayName() {
            return displayName;
        }
    }
}
