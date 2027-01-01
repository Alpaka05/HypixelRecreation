package net.swofty.type.skyblockgeneric.item.handlers.reforge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.tag.Tag;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.region.mining.MiningBlockClassification;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.user.SkyBlockInventory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/** The special bonuses of the reforges that reforge stones apply. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReforgeBonuses {
    private static final List<PlayerItemOrigin> ARMOR = List.of(PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE,
            PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS);
    private static final Set<ServerType> MINING_ISLANDS = Set.of(ServerType.SKYBLOCK_GOLD_MINE,
            ServerType.SKYBLOCK_DEEP_CAVERNS, ServerType.SKYBLOCK_DWARVEN_MINES);
    private static final Set<EnchantmentType> BLOOD_SOAKED_ENCHANTMENTS = Set.of(EnchantmentType.LIFE_STEAL,
            EnchantmentType.DRAIN, EnchantmentType.VAMPIRISM);

    private static final int INVENTORY_SLOTS = 36;
    private static final double FABLED_MAX_BONUS = 0.15;
    private static final int FANGED_HIT = 7;
    private static final double RIDICULOUS_CRIT_CHANCE = 20;
    private static final int OXIDIZING_BLOCKS = 10;
    private static final long OXIDIZING_WINDOW_MS = 30_000;
    private static final double BLOODSHOT_COCOON_CHANCE = 2.5;
    private static final int CHOMP_MAX_PERCENT = 20;
    private static final int MANTID_KILLS = 20;
    private static final double MANTID_PEST_CHANCE = 0.25;
    private static final long MANTID_WINDOW_MS = 600_000;
    private static final Tag<Deque<Long>> PESTS_KILLED_AT = Tag.Transient("reforge-pests-killed-at");
    private static final Tag<Deque<Long>> MINED_AT = Tag.Transient("reforge-mined-at");

    private static final double GILDED_CHANCE = 0.01;
    private static final double GILDED_RADIUS = 10;
    /** Chance in percent, least and most coins. */
    private static final double[][] GILDED_COINS = {
            {74.99, 100, 1_000}, {21, 1_000, 5_000}, {3.1, 5_000, 50_000}, {0.81, 50_000, 250_000},
            {0.08, 250_000, 1_000_000}, {0.01, 1_000_000, 50_000_000}
    };

    public static boolean has(@Nullable SkyBlockItem item, String reforgeId) {
        if (item == null || item.isAir()) return false;
        Reforge reforge = item.getAttributeHandler().getReforge();
        return reforge != null && reforge.getId().equals(reforgeId);
    }

    /** How many worn armor and equipment pieces have the reforge. */
    public static int worn(SkyBlockPlayer player, String reforgeId) {
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());
        int pieces = (int) ARMOR.stream().filter(origin -> has(cache.get(origin), reforgeId)).count();
        SkyBlockInventory inventory = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue();
        for (UnderstandableSkyBlockItem item : new UnderstandableSkyBlockItem[]{inventory.getNecklace(),
                inventory.getCloak(), inventory.getBelt(), inventory.getGloves()}) {
            if (item != null && has(new SkyBlockItem(item), reforgeId)) pieces++;
        }
        return pieces;
    }

    private static boolean isHolding(SkyBlockPlayer player, String reforgeId) {
        return has(new SkyBlockItem(player.getItemInMainHand()), reforgeId);
    }

    /** The reforge's own statistics for the item's rarity, which a Recombobulator 3000 raises by one. */
    public static ItemStatistics getReforgeStatistics(SkyBlockItem item, Reforge reforge) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        Rarity rarity = handler.isRecombobulated() ? handler.getRarity().upgrade() : handler.getRarity();
        return reforge.getAfterCalculation(ItemStatistics.empty(), rarity.ordinal() + 1);
    }

    /** What the bonus adds while the item is held or worn, on top of the reforge's own statistics. */
    public static ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem item, Reforge reforge) {
        return switch (reforge.getId()) {
            case "Withered" -> base(ItemStatistic.STRENGTH, player.getDungeonData().catacombsLevel());
            case "Ancient" -> base(ItemStatistic.CRITICAL_DAMAGE, player.getDungeonData().catacombsLevel());
            case "Spiked" -> base(ItemStatistic.BONUS_ATTACK_SPEED, EssencePerk.TWO_HEADED_STRIKE.getValue(player));
            case "Suspicious" -> base(ItemStatistic.DAMAGE, 15);
            case "Loving" -> base(ItemStatistic.ABILITY_DAMAGE, 5);
            case "Perfect" -> percent(ItemStatistic.DEFENSE, 2);
            case "Auspicious" -> percent(ItemStatistic.MINING_FORTUNE, 1);
            case "Renowned" -> {
                ItemStatistics.Builder combat = ItemStatistics.builder();
                ItemStatistic.COMBAT_STATS.forEach(statistic -> combat.withAdditivePercentage(statistic, 1D));
                yield combat.withBase(ItemStatistic.BONUS_ATTACK_SPEED, EssencePerk.TWO_HEADED_STRIKE.getValue(player)).build();
            }
            case "Coldfused" -> hasWispPet(player) ? ItemStatistics.builder()
                    .withBase(ItemStatistic.STRENGTH, 75D)
                    .withBase(ItemStatistic.CRITICAL_DAMAGE, 55D).build() : ItemStatistics.empty();
            case "Fruitful" -> MINING_ISLANDS.contains(server())
                    ? base(ItemStatistic.DEFENSE, 75) : ItemStatistics.empty();
            case "Empowered" -> server() == ServerType.SKYBLOCK_DUNGEON
                    ? base(ItemStatistic.MENDING, 10) : ItemStatistics.empty();
            case "Trashy" -> server() == ServerType.SKYBLOCK_BACKWATER_BAYOU
                    ? base(ItemStatistic.TREASURE_CHANCE, 1) : ItemStatistics.empty();
            case "Salty" -> server() == ServerType.SKYBLOCK_JERRYS_WORKSHOP
                    ? getReforgeStatistics(item, reforge) : ItemStatistics.empty();
            case "Thorny" -> base(ItemStatistic.OVERBLOOM,
                    0.1 * player.getEnchantmentHandler().getTotalArmorLevel(EnchantmentType.THORNS));
            case "Mantid" -> base(ItemStatistic.BONUS_PEST_CHANCE, MANTID_PEST_CHANCE * recentPestKills(player));
            case "Oxidizing" -> hasMinedRecently(player) ? base(ItemStatistic.SPEED, 25) : ItemStatistics.empty();
            default -> ItemStatistics.empty();
        };
    }

    private static ItemStatistics base(ItemStatistic statistic, double value) {
        return ItemStatistics.builder().withBase(statistic, value).build();
    }

    private static ItemStatistics percent(ItemStatistic statistic, double value) {
        return ItemStatistics.builder().withAdditivePercentage(statistic, value).build();
    }

    private static ServerType server() {
        return HypixelConst.getTypeLoader().getType();
    }

    private static boolean hasWispPet(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null) return false;
        ItemType type = pet.getAttributeHandler().getPotentialType();
        return type != null && type.name().contains("WISP");
    }

    public static double meleeMultiplier(SkyBlockPlayer player, SkyBlockItem weapon, SkyBlockMob mob, boolean critical) {
        if (critical && has(weapon, "Fabled")) {
            return 1 + ThreadLocalRandom.current().nextDouble(FABLED_MAX_BONUS);
        }
        if (has(weapon, "Fanged") && (mob.getHitsBy(player.getUuid()) + 1) % FANGED_HIT == 0) return 2;
        return 1;
    }

    /** @param impact where the arrow hit; the head reaches as far below the eyes as above them */
    public static double arrowMultiplier(SkyBlockPlayer shooter, SkyBlockMob mob, Point impact) {
        double eyes = mob.getEyeHeight();
        double chin = mob.getPosition().y() + eyes - (mob.getBoundingBox().height() - eyes);
        if (impact.y() < chin) return 1;
        SkyBlockItem bow = new SkyBlockItem(shooter.getItemInMainHand());
        if (has(bow, "Precise")) return 1.1;
        return has(bow, "Headstrong") ? 1.08 : 1;
    }

    public static double incomingMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        double reduction = 0;
        if (mob.getMobTypes().contains(MobType.INFERNAL)) reduction += 0.02 * worn(player, "Cubic");
        if (mob.getMobTypes().contains(MobType.UNDEAD)) reduction += 0.02 * worn(player, "Undead");
        return 1 - reduction;
    }

    public static double defenseAgainst(SkyBlockPlayer player, SkyBlockMob mob) {
        return mob instanceof SeaCreatureMob ? 25D * worn(player, "Calcified") : 0;
    }

    public static int bonusLevels(SkyBlockPlayer player, EnchantmentType enchantment) {
        return BLOOD_SOAKED_ENCHANTMENTS.contains(enchantment) ? worn(player, "Blood-Soaked") : 0;
    }

    public static boolean blocksSlayerProgress(SkyBlockPlayer player) {
        return isHolding(player, "Slippery") || isHolding(player, "Tangled");
    }

    public static int firePillarHits(SkyBlockPlayer player) {
        return isHolding(player, "Coldfused") ? 2 : 1;
    }

    public static void onFirePillarBroken(SkyBlockPlayer player) {
        if (!isHolding(player, "Coldfused")) return;
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.TRUE_DEFENSE, 30D)
                        .withAdditivePercentage(ItemStatistic.DAMAGE, 15D).build())
                .withExpirationInMs(60_000).withDisplayName("Coldfused").build());
    }

    public static void onTransmission(SkyBlockPlayer player) {
        int pieces = worn(player, "Hyper");
        if (pieces == 0) return;
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(base(ItemStatistic.SPEED, 5D * pieces))
                .withExpirationInMs(5_000).withDisplayName("Hyper").build());
    }

    /** Needs the crit chance it takes away, and does not stack with itself. */
    public static void onSneak(SkyBlockPlayer player) {
        if (worn(player, "Ridiculous") == 0 || player.getStatistics().hasActiveStatistic("Ridiculous")) return;
        if (player.getStatistics().allStatistics().getOverall(ItemStatistic.CRITICAL_CHANCE) < RIDICULOUS_CRIT_CHANCE) return;
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(base(ItemStatistic.DEFENSE, 30))
                .withExpirationInMs(5_000).withDisplayName("Ridiculous").build());
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(base(ItemStatistic.CRITICAL_CHANCE, -RIDICULOUS_CRIT_CHANCE))
                .withExpirationInMs(20_000).withDisplayName("Ridiculous Crit Chance").build());
        player.setMana(Math.min(player.getMaxMana(), player.getMana() + 50));
    }

    public static void onMobKilled(SkyBlockPlayer player, SkyBlockMob mob) {
        if (mob instanceof SeaCreatureMob seaCreature) onSeaCreatureKilled(player, seaCreature);
        if (!isHolding(player, "Gilded") || player.isIronman() || player.getInstance() == null) return;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() >= GILDED_CHANCE) return;

        double coins = gildedCoins(random.nextDouble(100), random.nextDouble());
        List<SkyBlockPlayer> nearby = player.getInstance().getNearbyEntities(player.getPosition(), GILDED_RADIUS).stream()
                .filter(SkyBlockPlayer.class::isInstance).map(SkyBlockPlayer.class::cast)
                .filter(other -> other != player && !other.isIronman())
                .toList();
        if (nearby.isEmpty()) return;
        Thread.startVirtualThread(() -> {
            List<SkyBlockPlayer> receivers = player.isCoop()
                    ? nearby.stream().filter(other -> !player.getCoop().members().contains(other.getUuid())).toList()
                    : nearby;
            if (!receivers.isEmpty()) receivers.get(random(receivers.size())).addCoins(coins);
        });
    }

    private static void onSeaCreatureKilled(SkyBlockPlayer player, SeaCreatureMob seaCreature) {
        if (isHolding(player, "Stiff")) player.giveLoot(new SkyBlockItem(ItemType.CHUM), 1, seaCreature.getPosition());
        if (!LavaSeaCreatureProfiles.ALL.contains(seaCreature.getProfile())) return;
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            SkyBlockItem rod = new SkyBlockItem(player.getInventory().getItemStack(slot));
            if (!has(rod, "Chomp") || rod.getAttributeHandler().getLavaSeaCreaturesKilled().contains(seaCreature.getMobID())) continue;
            player.updateItemInSlot(slot, item -> item.getAttributeHandler().addLavaSeaCreatureKilled(seaCreature.getMobID()));
        }
    }

    /** How much less health, in percent, the Lava Sea Creatures fished with this rod have. */
    public static int lavaSeaCreatureReduction(SkyBlockItem rod) {
        return has(rod, "Chomp")
                ? Math.min(CHOMP_MAX_PERCENT, rod.getAttributeHandler().getLavaSeaCreaturesKilled().size()) : 0;
    }

    public static boolean rollsCocoon(SkyBlockPlayer player) {
        return worn(player, "Bloodshot") > 0 && ThreadLocalRandom.current().nextDouble(100) < BLOODSHOT_COCOON_CHANCE;
    }

    public static double candyMultiplier(SkyBlockPlayer player) {
        return 1 + 0.01 * worn(player, "Candied");
    }

    public static double forestWhispersMultiplier(SkyBlockPlayer player) {
        return 1 + 0.01 * worn(player, "Marshy");
    }

    public static double pestFortune(SkyBlockItem vacuum) {
        return has(vacuum, "Beady") ? 100 : 0;
    }

    public static double pestDamageMultiplier(SkyBlockItem vacuum) {
        return has(vacuum, "Buzzing") ? 2 : 1;
    }

    public static void onPestKilled(SkyBlockPlayer player) {
        remember(player, PESTS_KILLED_AT, MANTID_KILLS);
    }

    private static int recentPestKills(SkyBlockPlayer player) {
        Deque<Long> killedAt = player.getTag(PESTS_KILLED_AT);
        if (killedAt == null) return 0;
        long oldest = System.currentTimeMillis() - MANTID_WINDOW_MS;
        synchronized (killedAt) {
            return (int) killedAt.stream().filter(time -> time >= oldest).count();
        }
    }

    private static int random(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    static double gildedCoins(double percentRoll, double amountRoll) {
        for (double[] tier : GILDED_COINS) {
            if (percentRoll < tier[0]) return Math.floor(tier[1] + (tier[2] - tier[1]) * amountRoll);
            percentRoll -= tier[0];
        }
        return GILDED_COINS[0][1];
    }

    public static void onBlockMined(SkyBlockPlayer player) {
        remember(player, MINED_AT, OXIDIZING_BLOCKS);
    }

    private static void remember(SkyBlockPlayer player, Tag<Deque<Long>> tag, int limit) {
        Deque<Long> times = player.getTag(tag);
        if (times == null) player.setTag(tag, times = new ArrayDeque<>());
        synchronized (times) {
            if (times.size() == limit) times.removeFirst();
            times.addLast(System.currentTimeMillis());
        }
    }

    private static boolean hasMinedRecently(SkyBlockPlayer player) {
        Deque<Long> minedAt = player.getTag(MINED_AT);
        if (minedAt == null) return false;
        synchronized (minedAt) {
            return minedAt.size() == OXIDIZING_BLOCKS
                    && System.currentTimeMillis() - minedAt.getFirst() <= OXIDIZING_WINDOW_MS;
        }
    }

    public static double miningSpread(SkyBlockItem tool, MineableBlock block) {
        if (has(tool, "Fleet") && block.getBlockType().equals(MiningBlockClassification.blockBlock())) return 50;
        return has(tool, "Lustrous") && ElectionManager.isPerkActive(SkyBlockMayor.Perk.MINING_FIESTA) ? 25 : 0;
    }

    public static double miningFortune(SkyBlockPlayer player, SkyBlockItem tool, MineableBlock block) {
        if (has(tool, "Mithraic") && block.isDwarvenMetal()) return 50;
        return has(tool, "Scraped") && block.isMiningBlock()
                && HotmAbilityService.breakingPower(player, tool) == block.getMiningHandler().getMiningPowerRequirement()
                ? 25 : 0;
    }
}
