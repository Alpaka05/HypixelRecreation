package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import net.kyori.adventure.key.Key;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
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
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerRewards;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A slayer mini-boss that turns up while grinding a Tier III or higher quest. Its kill counts toward
 * the quest for up to five players who hurt it; it leaves after 60 s without being hit. Mods spot them
 * by the name ({@code Flare Demon} ...).
 */
public final class SlayerMiniBossMob extends SkyBlockMob {
    private static final ThreadLocal<Kind> IN_CONSTRUCTION = new ThreadLocal<>();
    private static final long IDLE_DESPAWN_MS = 60_000L;
    private static final int MAX_CREDITED_PLAYERS = 5;

    private final Kind kind;
    private final UUID ownerUuid;
    private long lastHit = System.currentTimeMillis();

    private SlayerMiniBossMob(UUID ownerUuid, Kind kind) {
        super(kind.slayer.entityType());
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
        StringBuilder symbols = new StringBuilder();
        for (MobType type : getMobTypes()) {
            symbols.append(type.getColor()).append(type.getNameTagSymbol());
        }
        return Text.of("<8>[<7>Lv{}<8>] {} " + (live().strong ? "<4>" : "<f>") + "<l>{}</l> <a>{}<f>/<a>{}<c>❤",
            live().level, Text.parse(symbols.toString()), live().displayName, SlayerFormat.health(getHealth()), SlayerFormat.health(live().health));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (damage.getAttacker() instanceof SkyBlockPlayer attacker
            && !SlayerService.canFight(attacker, ownerUuid, kind.slayer, kind.tier)) {
            return false;
        }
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

    @Override
    public void kill() {
        super.kill();
        UUID killer = getLastDamageSource() != null && getLastDamageSource().getAttacker() instanceof SkyBlockPlayer player
            ? player.getUuid() : null;
        getDamageContributions().entrySet().stream()
            .filter(entry -> !entry.getKey().equals(killer))
            .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed())
            .limit(MAX_CREDITED_PLAYERS - 1)
            .map(entry -> SlayerService.loadedPlayer(entry.getKey()))
            .filter(Objects::nonNull)
            .forEach(assistant -> {
                SlayerService.handleMobKill(assistant, this);
                assistant.getSkills().increase(assistant, getSkillCategory(), (double) kind.combatXp);
                assistant.sendMessage("<e>You received kill credit for assisting on a slayer miniboss!");
            });
    }

    @Override
    protected void awardDrops(SkyBlockPlayer player, @Nullable SkyBlockLootTable table, boolean shared) {
        super.awardDrops(player, table, shared);
        if (!shared && SlayerRewards.bonusLevel(player.getSlayerData()) >= SlayerRewards.BONUS_TOKENS_LEVEL) {
            token().ifPresent(token -> player.giveLoot(
                new SkyBlockItem(token, SlayerRewards.BONUS_TOKENS), SlayerRewards.BONUS_TOKENS, getPosition()));
        }
    }

    private Optional<ItemType> token() {
        SlayerDefinition definition = SlayerRegistry.get(live().slayer);
        SlayerTierDefinition tier = definition == null ? null : definition.tiers().get(live().tier);
        return tier == null ? Optional.empty() : tier.tokenItem();
    }

    @Override public String getDisplayName() { return live().displayName; }
    @Override public Integer getLevel() { return live().level; }
    @Override public List<MobType> getMobTypes() {
        SlayerDefinition definition = SlayerRegistry.get(live().slayer);
        return definition == null ? List.of() : definition.bossMobTypes();
    }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500L; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(live().combatXp, 1, live().xpOrbs); }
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
        int tokens = live().tokens;
        return new SkyBlockLootTable(Key.key("skyblock", "slayer_miniboss/" + live().name().toLowerCase())) {
            @Override
            public @NonNull List<LootRecord> getLootTable() {
                return token()
                    .map(token -> List.of(new LootRecord(token, tokens, 100, BestiaryDropRarity.COMMON)))
                    .orElse(List.of());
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

    /** Every mini-boss with the quest tier it belongs to; {@code strong} ones are the rarer of two. */
    public enum Kind {
        REVENANT_SYCOPHANT(SlayerType.REVENANT_HORROR, SlayerTier.III, false, "Revenant Sycophant", 114, 50_000, 400, 513, 342, 1),
        REVENANT_CHAMPION(SlayerType.REVENANT_HORROR, SlayerTier.IV, false, "Revenant Champion", 179, 250_000, 800, 1_074, 537, 2),
        DEFORMED_REVENANT(SlayerType.REVENANT_HORROR, SlayerTier.IV, true, "Deformed Revenant", 217, 500_000, 1_200, 1_302, 651, 5),
        ATONED_CHAMPION(SlayerType.REVENANT_HORROR, SlayerTier.V, false, "Atoned Champion", 271, 1_000_000, 2_400, 2_032, 813, 2),
        ATONED_REVENANT(SlayerType.REVENANT_HORROR, SlayerTier.V, true, "Atoned Revenant", 329, 2_500_000, 3_600, 2_467, 987, 5),

        TARANTULA_VERMIN(SlayerType.TARANTULA_BROODFATHER, SlayerTier.III, false, "Tarantula Vermin", 143, 100_000, 600, 643, 429, 1),
        TARANTULA_BEAST(SlayerType.TARANTULA_BROODFATHER, SlayerTier.IV, false, "Tarantula Beast", 210, 500_000, 1_000, 1_260, 630, 2),
        MUTANT_TARANTULA(SlayerType.TARANTULA_BROODFATHER, SlayerTier.IV, true, "Mutant Tarantula", 251, 750_000, 2_000, 1_506, 753, 5),
        PRIMORDIAL_JOCKEY(SlayerType.TARANTULA_BROODFATHER, SlayerTier.V, false, "Primordial Jockey", 304, 1_750_000, 3_000, 2_280, 912, 4),
        PRIMORDIAL_VISCOUNT(SlayerType.TARANTULA_BROODFATHER, SlayerTier.V, true, "Primordial Viscount", 342, 3_000_000, 4_000, 2_565, 1_026, 8),

        PACK_ENFORCER(SlayerType.SVEN_PACKMASTER, SlayerTier.III, false, "Pack Enforcer", 207, 500_000, 900, 931, 621, 1),
        SVEN_FOLLOWER(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, false, "Sven Follower", 260, 1_250_000, 1_500, 1_560, 780, 2),
        SVEN_ALPHA(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, true, "Sven Alpha", 296, 2_000_000, 2_200, 1_776, 888, 5),
        FOLLOWER_SOUL(SlayerType.SVEN_PACKMASTER, SlayerTier.V, false, "Follower Soul", 320, 3_000_000, 2_500, 2_400, 960, 4),
        PRIMAL_SOUL(SlayerType.SVEN_PACKMASTER, SlayerTier.V, true, "Primal Soul", 396, 10_000_000, 3_500, 2_970, 1_188, 8),

        VOIDLING_DEVOTEE(SlayerType.VOIDGLOOM_SERAPH, SlayerTier.III, false, "Voidling Devotee", 373, 7_500_000, 3_000, 1_678, 1_119, 1),
        VOIDLING_RADICAL(SlayerType.VOIDGLOOM_SERAPH, SlayerTier.IV, false, "Voidling Radical", 448, 15_000_000, 6_000, 2_688, 1_344, 2),
        VOIDCRAZED_MANIAC(SlayerType.VOIDGLOOM_SERAPH, SlayerTier.IV, true, "Voidcrazed Maniac", 512, 30_000_000, 9_000, 3_072, 1_536, 5),

        FLARE_DEMON(SlayerType.INFERNO_DEMONLORD, SlayerTier.III, false, "Flare Demon", 381, 8_750_000, 3_000, 1_714, 1_143, 1),
        KINDLEHEART_DEMON(SlayerType.INFERNO_DEMONLORD, SlayerTier.IV, false, "Kindleheart Demon", 456, 17_500_000, 6_000, 2_736, 1_368, 2),
        BURNINGSOUL_DEMON(SlayerType.INFERNO_DEMONLORD, SlayerTier.IV, true, "Burningsoul Demon", 522, 35_000_000, 9_000, 3_132, 1_566, 5);

        final SlayerType slayer;
        final SlayerTier tier;
        final boolean strong;
        final String displayName;
        final int level;
        final double health;
        final double damage;
        final int combatXp;
        final int xpOrbs;
        final int tokens;

        Kind(SlayerType slayer, SlayerTier tier, boolean strong, String displayName, int level, double health,
             double damage, int combatXp, int xpOrbs, int tokens) {
            this.slayer = slayer;
            this.tier = tier;
            this.strong = strong;
            this.displayName = displayName;
            this.level = level;
            this.health = health;
            this.damage = damage;
            this.combatXp = combatXp;
            this.xpOrbs = xpOrbs;
            this.tokens = tokens;
        }

        public String displayName() {
            return displayName;
        }

        public SlayerType slayer() {
            return slayer;
        }

        /** The mini-boss for a quest, or null when that boss and tier has none. */
        public static @Nullable Kind of(SlayerType slayer, SlayerTier tier, boolean strong) {
            Kind weaker = null;
            for (Kind kind : values()) {
                if (kind.slayer != slayer || kind.tier != tier) {
                    continue;
                }
                if (kind.strong == strong) {
                    return kind;
                }
                weaker = kind;
            }
            return weaker;
        }

        /** How often the stronger mini-boss of a quest shows up instead of the weaker one. */
        public static double strongChance(SlayerType slayer, SlayerTier tier) {
            if (slayer == SlayerType.SVEN_PACKMASTER) {
                return 1D / 8;
            }
            if (slayer == SlayerType.TARANTULA_BROODFATHER && tier == SlayerTier.V) {
                return 1D / 3;
            }
            return 1D / 5;
        }
    }
}
