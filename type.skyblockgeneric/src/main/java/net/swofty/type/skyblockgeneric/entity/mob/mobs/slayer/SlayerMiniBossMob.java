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
 * Kindleheart and Burningsoul Demon on IV; the Voidlings on Voidgloom III+). Its kill counts toward the
 * quest; it leaves after 60 s without being hit. Mods spot them by the name ({@code Flare Demon} ...).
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
        return Text.of("<8>[<7>Lv{}<8>] " + live().mobType.getColor() + live().mobType.getNameTagSymbol() + " "
                + live().colourTag + "<l>{}</l> <a>{}<f>/<a>{}<c>❤",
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
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(live().combatXp, 0, 0); }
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
        ItemType token = live().token;
        int amount = live().tokenAmount;
        return new SkyBlockLootTable(Key.key("skyblock", "slayer_miniboss/" + getClass().getSimpleName().toLowerCase())) {
            @Override
            public @NonNull List<LootRecord> getLootTable() {
                return List.of(new LootRecord(token, amount, 100, BestiaryDropRarity.COMMON));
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
        FLARE_DEMON("Flare Demon", "<c>", MobType.INFERNAL, EntityType.BLAZE, 381, 8_750_000, 3_000, 2_857, ItemType.DERELICT_ASHE, 1),
        KINDLEHEART_DEMON("Kindleheart Demon", "<c>", MobType.INFERNAL, EntityType.BLAZE, 456, 17_500_000, 6_000, 3_420, ItemType.DERELICT_ASHE, 2),
        BURNINGSOUL_DEMON("Burningsoul Demon", "<4>", MobType.INFERNAL, EntityType.BLAZE, 522, 35_000_000, 9_000, 3_915, ItemType.DERELICT_ASHE, 5),
        VOIDLING_DEVOTEE("Voidling Devotee", "<c>", MobType.ENDER, EntityType.ENDERMAN, 373, 7_500_000, 3_000, 1_678, ItemType.NULL_SPHERE, 1),
        VOIDLING_RADICAL("Voidling Radical", "<c>", MobType.ENDER, EntityType.ENDERMAN, 448, 15_000_000, 6_000, 2_688, ItemType.NULL_SPHERE, 2),
        VOIDCRAZED_MANIAC("Voidcrazed Maniac", "<4>", MobType.ENDER, EntityType.ENDERMAN, 512, 30_000_000, 9_000, 3_072, ItemType.NULL_SPHERE, 5);

        final String displayName;
        final String colourTag;
        final MobType mobType;
        final EntityType entityType;
        final int level;
        final double health;
        final double damage;
        final int combatXp;
        final ItemType token;
        final int tokenAmount;

        Kind(String displayName, String colourTag, MobType mobType, EntityType entityType, int level, double health,
             double damage, int combatXp, ItemType token, int tokenAmount) {
            this.displayName = displayName;
            this.colourTag = colourTag;
            this.mobType = mobType;
            this.entityType = entityType;
            this.level = level;
            this.health = health;
            this.damage = damage;
            this.combatXp = combatXp;
            this.token = token;
            this.tokenAmount = tokenAmount;
        }

        public String displayName() {
            return displayName;
        }
    }
}
