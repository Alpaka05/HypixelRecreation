package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.Getter;
import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The permanent perks of the essence shops. Names are stored in the profile, so they must never change. */
@Getter
public enum EssencePerk {
    BOSS_LUCK(Essence.UNDEAD, "Boss Luck", Material.CHEST, new double[]{1, 3, 5, 10}, new int[]{100, 1_000, 10_000, 100_000},
            "<7>Increases the quality of rewards",
            "<7>from bosses in <c>The Catacombs <7>by",
            "<a>{}%<7>."),
    LOOTING(Essence.UNDEAD, "Looting", Material.GOLDEN_SWORD, steps(5, 2), new int[]{1_000, 2_000, 3_000, 4_000, 5_000},
            "<7>Increases the quality of loot from",
            "<7>mobs in <c>The Catacombs <7>by <a>{}%<7>."),
    HELP_OF_THE_FAIRIES(Essence.UNDEAD, "Help of the Fairies", new double[]{1}, new int[]{100_000},
            "<7>Start every run in <c>The Catacombs",
            "<7>with an invisible <9>Revive Stone<7>."),
    HEALTH_ESSENCE(Essence.UNDEAD, "Health Essence", Material.GOLDEN_APPLE, steps(5, 25),
            new int[]{1_000, 2_500, 5_000, 10_000, 25_000},
            "<7>Gain <a>+{} <c>❤ Health <7>while in <c>The",
            "<c>Catacombs<7>."),
    DEFENSE_ESSENCE(Essence.UNDEAD, "Defense Essence", Material.IRON_CHESTPLATE, steps(5, 10), catacombsCosts(),
            "<7>Gain <a>+{} <a>❈ Defense <7>while in <c>The",
            "<c>Catacombs<7>."),
    STRENGTH_ESSENCE(Essence.UNDEAD, "Strength Essence", Material.BLAZE_POWDER, steps(5, 10), catacombsCosts(),
            "<7>Gain <a>+{} <c>❁ Strength <7>while in <c>The",
            "<c>Catacombs<7>."),
    INTELLIGENCE_ESSENCE(Essence.UNDEAD, "Intelligence Essence", Material.ENCHANTED_BOOK, steps(5, 15), catacombsCosts(),
            "<7>Gain <a>+{} <b>✎ Intelligence <7>while in",
            "<c>The Catacombs<7>."),
    CRITICAL_ESSENCE(Essence.UNDEAD, "Critical Essence", Material.DIAMOND_SWORD, steps(5, 10),
            new int[]{1_000, 3_000, 10_000, 20_000, 50_000},
            "<7>Gain <a>+{} <9>☠ Crit Damage <7>while in",
            "<c>The Catacombs<7>."),

    FORBIDDEN_HEALTH(Essence.WITHER, "Forbidden Health", Material.GOLDEN_APPLE, steps(5, 2), forbiddenCosts(),
            "<7>Increases your <c>❤ Health <7>by <a>+{}<7>."),
    FORBIDDEN_DEFENSE(Essence.WITHER, "Forbidden Defense", Material.IRON_CHESTPLATE, steps(5, 1), forbiddenCosts(),
            "<7>Increases your <a>❈ Defense <7>by <a>+{}<7>."),
    FORBIDDEN_SPEED(Essence.WITHER, "Forbidden Speed", Material.SUGAR, steps(2, 1), new int[]{100, 250},
            "<7>Increases your <f>✦ Speed <7>by <a>+{}<7>."),
    FORBIDDEN_INTELLIGENCE(Essence.WITHER, "Forbidden Intelligence", Material.ENCHANTED_BOOK, steps(5, 2), forbiddenCosts(),
            "<7>Increases your <b>✎ Intelligence <7>by",
            "<a>+{}<7>."),
    FORBIDDEN_STRENGTH(Essence.WITHER, "Forbidden Strength", Material.BLAZE_POWDER, steps(5, 1), forbiddenCosts(),
            "<7>Increases your <c>❁ Strength <7>by <a>+{}<7>."),
    FORBIDDEN_BLESSING(Essence.WITHER, "Forbidden Blessing", Material.BEACON, steps(10, 1), rising(10, 200),
            "<7>Blessings are <a>{}% <7>stronger for you",
            "<7>in <c>The Catacombs<7>."),
    ECHOS_OF_THE_LOST(Essence.WITHER, "Echos of the Lost", steps(5, 1), new int[]{250, 500, 1_000, 2_000, 5_000},
            "<7>Finding a secret restores <a>{} <7>charges",
            "<7>of your <c>Dungeonbreaker<7>."),

    ONE_PUNCH(Essence.DRAGON, "One Punch", Material.PISTON, steps(5, 500), rising(5, 100),
            "<7>Your first hit on Endermen and",
            "<7>Endermites deals <a>+{} <7>damage."),
    RECHARGE(Essence.DRAGON, "Recharge", Material.LAPIS_LAZULI, steps(10, 2), fill(10, 100),
            "<7>Regain <b>{} Mana <7>when killing Endermen",
            "<7>and Endermites."),
    RAGEBORN(Essence.DRAGON, "Rageborn", Material.DRAGON_HEAD, steps(5, 2), new int[]{125, 250, 500, 1_000, 1_500},
            "<7>Gain <a>+{} <c>⫽ Ferocity <7>against Dragons."),
    ZEALUCK(Essence.DRAGON, "Zealuck", Material.ENDER_EYE, steps(5, 2), new int[]{150, 500, 1_250, 2_000, 3_000},
            "<7>Increases the chance to find a",
            "<7>special Zealot by <a>{}%<7>."),
    ENDER_TRAINING(Essence.DRAGON, "Ender Training", Material.WRITABLE_BOOK, new double[]{3, 5, 7}, trainingCosts(),
            "<7>Gain <a>+{} <3>☯ Combat Wisdom <7>while in <d>The",
            "<d>End<7>."),
    INFUSED_DRAGON(Essence.DRAGON, "Infused Dragon", Material.DRAGON_EGG, steps(5, 2), new int[]{500, 1_500, 2_500, 3_500, 4_500},
            "<7>Your <6>Ender Dragon Pet <7>grants",
            "<a>+{} <9>☠ Crit Damage<7>."),
    TWO_HEADED_STRIKE(Essence.DRAGON, "Two-Headed Strike", Material.DRAGON_BREATH, steps(5, 2),
            new int[]{1_500, 2_250, 3_250, 4_500, 6_500},
            "<a>Renowned <7>and <a>Spiked <7>reforges apply",
            "<7>an extra <a>+{} <e>⚔ Bonus Attack Speed",
            "<7>on your gear."),
    DRAGON_PIPER(Essence.DRAGON, "Dragon Piper", Material.NOTE_BLOCK, new double[]{10}, new int[]{5_000},
            "<7>Increases the chance of a <6>Superior",
            "<6>Dragon <7>by <a>{}% <7>if you placed a",
            "<5>Summoning Eye<7>. <8>Does not stack."),
    UNBRIDLED_RAGE(Essence.DRAGON, "Unbridled Rage", Material.IRON_SWORD, steps(5, 2), classCosts(),
            "<7>Gain <a>+{}% <7>Berserk Class Experience."),

    EMPOWERED_AGILITY(Essence.SPIDER, "Empowered Agility", Material.RABBIT_FOOT, steps(10, 1), growingCosts(),
            "<7>Movement abilities cost <a>{}% <7>less",
            "<b>Mana<7>."),
    VERMIN_CONTROL(Essence.SPIDER, "Vermin Control", Material.COBWEB, steps(5, 3), spiderCosts(),
            "<7>Take <a>{}% <7>less damage from Spiders."),
    BANE(Essence.SPIDER, "Bane", Material.SPIDER_EYE, steps(5, 3), spiderCosts(),
            "<7>Deal <a>+{}% <7>damage to Spiders."),
    SPIDER_TRAINING(Essence.SPIDER, "Spider Training", Material.WRITABLE_BOOK, new double[]{3, 5, 10}, trainingCosts(),
            "<7>Gain <a>+{} <3>☯ Combat Wisdom <7>while in the",
            "<c>Spider's Den<7>."),
    TOXOPHILITE(Essence.SPIDER, "Toxophilite", Material.BOW, steps(5, 2), classCosts(),
            "<7>Gain <a>+{}% <7>Archer Class Experience."),

    COLD_EFFICIENCY(Essence.ICE, "Cold Efficiency", Material.BLAZE_ROD, steps(5, 2), classCosts(),
            "<7>Gain <a>+{}% <7>Mage Class Experience."),
    COOLED_FORGES(Essence.ICE, "Cooled Forges", Material.ANVIL, steps(5, 4), new int[]{100, 1_000, 2_000, 3_000, 5_000},
            "<a>{}% <7>chance to receive double <d>Essence",
            "<7>when salvaging items."),
    FROZEN_SKIN(Essence.ICE, "Frozen Skin", steps(5, 2), classCosts(),
            "<7>Gain <a>+{} <b>❄ Cold Resistance<7>."),
    SEASON_OF_JOY(Essence.ICE, "Season of Joy", steps(10, 1),
            new int[]{200, 400, 800, 1_500, 2_100, 3_000, 3_000, 4_000, 4_000, 4_000},
            "<7>Gain <a>+{}% <7>bonus gift chance during",
            "<7>the <c>Gift Attack <7>event."),
    DRAKE_PIPER(Essence.ICE, "Drake Piper", Material.NOTE_BLOCK, new double[]{10}, new int[]{2_000},
            "<7>Increases the chance to fish up a",
            "<4>Reindrake <7>in <c>Jerry's Workshop <7>by",
            "<a>{}%<7>."),

    HEART_OF_GOLD(Essence.GOLD, "Heart of Gold", Material.GOLDEN_APPLE, steps(5, 2), classCosts(),
            "<7>Gain <a>+{}% <7>Healer Class Experience."),
    TREASURE_OF_THE_EARTH(Essence.GOLD, "Treasure of the Earth", steps(5, 2), new int[]{150, 500, 1_250, 2_000, 3_000},
            "<7>Increases the chance to find Worms and",
            "<7>Scathas in Hard Stone by <a>{}%<7>."),
    DWARVEN_TRAINING(Essence.GOLD, "Dwarven Training", Material.WRITABLE_BOOK, new double[]{3, 5, 10}, trainingCosts(),
            "<7>Gain <a>+{} <3>☯ Mining Wisdom <7>on Mining",
            "<7>Islands."),
    UNBREAKING(Essence.GOLD, "Unbreaking", Material.GOLDEN_CHESTPLATE, steps(5, 2), new int[]{150, 500, 1_250, 2_000, 3_000},
            "<7>Increases your <4>♨ Vitality <7>by <a>+{}<7>."),
    EAGER_MINER(Essence.GOLD, "Eager Miner", Material.GOLDEN_PICKAXE, steps(10, 10), rising(10, 100),
            "<7>Gain <a>+{} <6>⸕ Mining Speed <7>on Mining",
            "<7>Islands."),
    MIDAS_LURE(Essence.GOLD, "Midas Lure", Material.FISHING_ROD, steps(10, 2), rising(10, 200),
            "<7>Increases the chance to catch <6><l>GOLD</l>",
            "<6>Trophy Fish <7>by <a>{}%<7>."),

    RADIANT_FISHER(Essence.DIAMOND, "Radiant Fisher", Material.FISHING_ROD, steps(10, 2), rising(10, 200),
            "<7>Increases the chance to catch <b><l>DIAMOND</l>",
            "<6>Trophy Fish <7>by <a>{}%<7>."),
    DIAMOND_IN_THE_ROUGH(Essence.DIAMOND, "Diamond in the Rough", Material.DIAMOND_CHESTPLATE, steps(5, 2), classCosts(),
            "<7>Gain <a>+{}% <7>Tank Class Experience."),
    RHINESTONE_INFUSION(Essence.DIAMOND, "Rhinestone Infusion", Material.AMETHYST_SHARD, steps(10, 2), rising(10, 100),
            "<7>Gain <a>+{} <6>☘ Gemstone Fortune <7>on",
            "<7>Mining Islands."),
    UNDER_PRESSURE(Essence.DIAMOND, "Under Pressure", Material.DIAMOND_SWORD, steps(5, 5), new int[]{125, 250, 500, 1_000, 1_500},
            "<7>Gain <a>+{} <c>❁ Strength <7>on Mining",
            "<7>Islands."),
    HIGH_ROLLER(Essence.DIAMOND, "High Roller", new double[]{1}, new int[]{5_000},
            "<7>Receive <a>+{} <7>drop from the <5>Crystal",
            "<5>Nucleus <7>Loot Bundle."),
    RETURN_TO_SENDER(Essence.DIAMOND, "Return to Sender", Material.DIAMOND_HELMET, steps(10, 10), growingCosts(),
            "<7>Increases the chance of a <b>Diamond",
            "<b>Goblin <7>spawning by <a>{}%<7>."),

    STRONGARM(Essence.CRIMSON, "Strongarm", Material.FISHING_ROD, new double[]{10, 25}, new int[]{1_000, 2_000},
            "<7>Your Fishing Rods pull Supplies and",
            "<7>Fuel Cells <a>{}% <7>further during the",
            "<c>Kuudra Boss Fight<7>."),
    FRESH_TOOLS(Essence.CRIMSON, "Fresh Tools", Material.WOODEN_AXE, new double[]{5, 7.5, 10, 12.5, 15}, rising(5, 200),
            "<a>{}% <7>chance to double the speed of",
            "<7>repairing Elle's Ballista for <a>5s",
            "<7>during the <c>Kuudra Boss Fight<7>."),
    HEADSTART(Essence.CRIMSON, "Headstart", Material.EMERALD, steps(5, 10), rising(5, 100),
            "<7>Start the <c>Kuudra Boss Fight<7> with <5>{}",
            "<7>Tokens."),
    KUUDRA_MASTER(Essence.CRIMSON, "Kuudra Master", Material.ZOMBIE_HEAD, new double[]{0.1}, new int[]{5_000},
            "<7>Deal <a>{}% <7>increased damage to",
            "<c>Kuudra's Minions<7>, multiplied by your",
            "<7>highest defeated wave in that tier or",
            "<7>higher. <8>(Max 10%)"),
    FUNGUS_FORTUNA(Essence.CRIMSON, "Fungus Fortuna", Material.MYCELIUM, steps(10, 2), rising(10, 100),
            "<7>Gain <a>+{} <6>☘ Mining Fortune <7>when mining",
            "<7>Mycelium."),
    HARENA_FORTUNA(Essence.CRIMSON, "Harena Fortuna", Material.RED_SAND, steps(10, 2), rising(10, 100),
            "<7>Gain <a>+{} <6>☘ Mining Fortune <7>when mining",
            "<7>Red Sand."),
    CRIMSON_TRAINING(Essence.CRIMSON, "Crimson Training", Material.WRITABLE_BOOK, new double[]{3, 5, 10}, trainingCosts(),
            "<7>Increases your <3>☯ Combat Wisdom <7>by",
            "<a>{} <7>while on the <c>Crimson Isle <7>and in the",
            "<c>Kuudra Boss Fight<7>."),
    WITHER_PIPER(Essence.CRIMSON, "Wither Piper", Material.NETHER_STAR, steps(5, 2), new int[]{500, 750, 1_250, 2_000, 3_000},
            "<a>{}% <7>increased chance to find",
            "<c>Vanquishers<7> on the <c>Crimson Isle<7>."),

    TRAPPED(Essence.FOREST, "Trapped", Material.TRIPWIRE_HOOK, steps(5, 1), rising(5, 100),
            "<7>Your Traps are <a>{}% <7>faster."),
    AXED(Essence.FOREST, "Axed", Material.IRON_AXE, new double[]{2}, new int[]{5_000},
            "<7>Axes grant <a>+{}% <7>of their stats."),
    EXTREME_PRESSURE(Essence.FOREST, "Extreme Pressure", steps(10, 3), rising(10, 100),
            "<7>Gain <a>+{} <9>Pressure Resistance<7>."),
    LUMBERJACK(Essence.FOREST, "Lumberjack", Material.OAK_LOG, steps(10, 2),
            new int[]{125, 250, 500, 1_000, 1_500, 2_000, 2_500, 3_000, 3_500, 4_000},
            "<7>Gain <a>+{} <6>☘ Foraging Fortune<7>."),
    TASTY(Essence.FOREST, "Tasty", steps(5, 2), new int[]{125, 250, 500, 1_000, 1_500},
            "<7>Berries are <a>{}% <7>stronger."),
    FOREST_TRAINING(Essence.FOREST, "Forest Training", Material.WRITABLE_BOOK, steps(3, 2), trainingCosts(),
            "<7>Gain <a>+{} <3>☯ Foraging Wisdom <7>on Foraging",
            "<7>Islands."),

    PREHISTORIAN(Essence.FOSSIL, "Prehistorian", steps(10, 1), rising(10, 50),
            "<7>Increases the chance to find a Fossil",
            "<7>Dye in the <6>Fossil Excavator <7>by <a>{}%<7>."),
    RESOURCEFUL(Essence.FOSSIL, "Resourceful", steps(5, 1), rising(5, 2_500),
            "<a>{}% <7>chance to not consume a key when",
            "<7>looting a <b>Frozen Corpse<7>."),
    CHILLED_TO_THE_BONE(Essence.FOSSIL, "Chilled To The Bone", Material.BONE, steps(10, 2), rising(10, 200),
            "<7>Increases the chance to catch <6>Skeleton",
            "<6>Fish <7>on the <c>Crimson Isle <7>by <a>{}%<7>."),
    DWARVEN_EXPERTISE(Essence.FOSSIL, "Dwarven Expertise", Material.PRISMARINE_CRYSTALS, steps(10, 2), rising(10, 100),
            "<7>Gain <a>+{} <6>☘ Dwarven Metal Fortune <7>on",
            "<7>Mining Islands."),
    SLEIGHT_OF_HAND(Essence.FOSSIL, "Sleight Of Hand", new double[]{1}, new int[]{2_000},
            "<7>Start the <6>Fossil Excavator <7>with <a>{}",
            "<7>additional charge."),
    CUT_LOOSE(Essence.FOSSIL, "Cut Loose", steps(5, 0.5), rising(5, 500),
            "<7>Killing Glacial mobs in a Glacite",
            "<7>Mineshaft grants <a>+{} <b>❄ Cold Resistance<7>.",
            "<8>Stacks up to 10 times.");

    private static final Set<ServerType> CATACOMBS = Set.of(ServerType.SKYBLOCK_DUNGEON);
    private static final Set<ServerType> MINING_ISLANDS = Set.of(ServerType.SKYBLOCK_GOLD_MINE,
            ServerType.SKYBLOCK_DEEP_CAVERNS, ServerType.SKYBLOCK_DWARVEN_MINES);
    private static final Set<ServerType> FORAGING_ISLANDS = Set.of(ServerType.SKYBLOCK_THE_PARK, ServerType.SKYBLOCK_GALATEA);

    /** @param islands where the perk counts, empty for everywhere */
    private record StatisticBonus(EssencePerk perk, ItemStatistic statistic, Set<ServerType> islands) {
    }

    private static final List<StatisticBonus> STATISTIC_BONUSES = List.of(
            new StatisticBonus(HEALTH_ESSENCE, ItemStatistic.HEALTH, CATACOMBS),
            new StatisticBonus(DEFENSE_ESSENCE, ItemStatistic.DEFENSE, CATACOMBS),
            new StatisticBonus(STRENGTH_ESSENCE, ItemStatistic.STRENGTH, CATACOMBS),
            new StatisticBonus(INTELLIGENCE_ESSENCE, ItemStatistic.INTELLIGENCE, CATACOMBS),
            new StatisticBonus(CRITICAL_ESSENCE, ItemStatistic.CRITICAL_DAMAGE, CATACOMBS),
            new StatisticBonus(FORBIDDEN_HEALTH, ItemStatistic.HEALTH, Set.of()),
            new StatisticBonus(FORBIDDEN_DEFENSE, ItemStatistic.DEFENSE, Set.of()),
            new StatisticBonus(FORBIDDEN_SPEED, ItemStatistic.SPEED, Set.of()),
            new StatisticBonus(FORBIDDEN_INTELLIGENCE, ItemStatistic.INTELLIGENCE, Set.of()),
            new StatisticBonus(FORBIDDEN_STRENGTH, ItemStatistic.STRENGTH, Set.of()),
            new StatisticBonus(ENDER_TRAINING, ItemStatistic.COMBAT_WISDOM, Set.of(ServerType.SKYBLOCK_THE_END)),
            new StatisticBonus(SPIDER_TRAINING, ItemStatistic.COMBAT_WISDOM, Set.of(ServerType.SKYBLOCK_SPIDERS_DEN)),
            new StatisticBonus(CRIMSON_TRAINING, ItemStatistic.COMBAT_WISDOM, Set.of(ServerType.SKYBLOCK_CRIMSON_ISLE)),
            new StatisticBonus(DWARVEN_TRAINING, ItemStatistic.MINING_WISDOM, MINING_ISLANDS),
            new StatisticBonus(UNBREAKING, ItemStatistic.VITALITY, Set.of()),
            new StatisticBonus(EAGER_MINER, ItemStatistic.MINING_SPEED, MINING_ISLANDS),
            new StatisticBonus(RHINESTONE_INFUSION, ItemStatistic.GEMSTONE_FORTUNE, MINING_ISLANDS),
            new StatisticBonus(UNDER_PRESSURE, ItemStatistic.STRENGTH, MINING_ISLANDS),
            new StatisticBonus(LUMBERJACK, ItemStatistic.FORAGING_FORTUNE, Set.of()),
            new StatisticBonus(FOREST_TRAINING, ItemStatistic.FORAGING_WISDOM, FORAGING_ISLANDS),
            new StatisticBonus(DWARVEN_EXPERTISE, ItemStatistic.DWARVEN_METAL_FORTUNE, MINING_ISLANDS));

    private final Essence essence;
    private final String displayName;
    private final Material icon;
    private final double[] values;
    private final int[] costs;
    private final List<String> description;
    private final boolean finished;

    EssencePerk(Essence essence, String displayName, Material icon, double[] values, int[] costs, String... description) {
        this(essence, displayName, icon, values, costs, true, description);
    }

    /** A perk of a system that does not exist yet. It is shown but cannot be bought. */
    EssencePerk(Essence essence, String displayName, double[] values, int[] costs, String... description) {
        this(essence, displayName, Material.GRAY_DYE, values, costs, false, description);
    }

    EssencePerk(Essence essence, String displayName, Material icon, double[] values, int[] costs, boolean finished,
                String... description) {
        this.essence = essence;
        this.displayName = displayName;
        this.icon = icon;
        this.values = values;
        this.costs = costs;
        this.finished = finished;
        this.description = List.of(description);
    }

    private static double[] steps(int levels, double step) {
        double[] values = new double[levels];
        Arrays.setAll(values, level -> step * (level + 1));
        return values;
    }

    private static int[] rising(int levels, int step) {
        int[] costs = new int[levels];
        Arrays.setAll(costs, level -> step * (level + 1));
        return costs;
    }

    private static int[] fill(int levels, int cost) {
        int[] costs = new int[levels];
        Arrays.fill(costs, cost);
        return costs;
    }

    private static int[] catacombsCosts() {
        return new int[]{1_000, 4_000, 6_000, 8_000, 10_000};
    }

    private static int[] forbiddenCosts() {
        return new int[]{100, 250, 500, 1_000, 1_500};
    }

    private static int[] trainingCosts() {
        return new int[]{250, 1_250, 5_000};
    }

    private static int[] classCosts() {
        return new int[]{1_000, 1_500, 2_000, 3_000, 5_000};
    }

    private static int[] spiderCosts() {
        return new int[]{100, 500, 1_000, 3_000, 5_000};
    }

    private static int[] growingCosts() {
        return new int[]{50, 75, 100, 150, 250, 400, 750, 1_000, 1_750, 2_500};
    }

    public static List<EssencePerk> of(Essence essence) {
        return Arrays.stream(values()).filter(perk -> perk.essence == essence).toList();
    }

    public int getMaximumLevel() {
        return costs.length;
    }

    public int getLevel(SkyBlockPlayer player) {
        Map<String, ? extends Number> levels = datapoint(player).getValue();
        Number level = levels.get(name());
        return level == null ? 0 : Math.min(level.intValue(), getMaximumLevel());
    }

    /** What the perk does for the player, 0 while it is locked. */
    public double getValue(SkyBlockPlayer player) {
        int level = getLevel(player);
        return level == 0 ? 0 : values[level - 1];
    }

    /** The factor of a perk whose value is a percentage on top. */
    public double getMultiplier(SkyBlockPlayer player) {
        return 1 + getValue(player) / 100;
    }

    public boolean upgrade(SkyBlockPlayer player) {
        int level = getLevel(player);
        if (!finished || level == getMaximumLevel() || essence.get(player) < costs[level]) return false;

        essence.add(player, -costs[level]);
        DatapointMapStringLong datapoint = datapoint(player);
        Map<String, Long> levels = new HashMap<>(datapoint.getValue());
        levels.put(name(), level + 1L);
        datapoint.setValue(levels);
        return true;
    }

    public static void unlockAll(SkyBlockPlayer player) {
        DatapointMapStringLong datapoint = datapoint(player);
        Map<String, Long> levels = new HashMap<>(datapoint.getValue());
        for (EssencePerk perk : values()) if (perk.finished) levels.put(perk.name(), (long) perk.getMaximumLevel());
        datapoint.setValue(levels);
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        ServerType server = HypixelConst.getTypeLoader().getType();
        ItemStatistics total = ItemStatistics.empty();
        for (StatisticBonus bonus : STATISTIC_BONUSES) {
            if (!bonus.islands().isEmpty() && !bonus.islands().contains(server)) continue;
            double value = bonus.perk().getValue(player);
            if (value > 0) total = total.addBase(bonus.statistic(), value);
        }
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet != null && pet.getAttributeHandler().getPotentialType() == ItemType.ENDER_DRAGON_PET) {
            total = total.addBase(ItemStatistic.CRITICAL_DAMAGE, INFUSED_DRAGON.getValue(player));
        }
        return total;
    }

    public static double miningFortune(SkyBlockPlayer player, MineableBlock block) {
        return switch (block) {
            case MYCELIUM -> FUNGUS_FORTUNA.getValue(player);
            case RED_SAND -> HARENA_FORTUNA.getValue(player);
            default -> 0;
        };
    }

    public static double classExperienceMultiplier(SkyBlockPlayer player, DungeonClassType dungeonClass) {
        return (switch (dungeonClass) {
            case HEALER -> HEART_OF_GOLD;
            case MAGE -> COLD_EFFICIENCY;
            case BERSERK -> UNBRIDLED_RAGE;
            case ARCHER -> TOXOPHILITE;
            case TANK -> DIAMOND_IN_THE_ROUGH;
        }).getMultiplier(player);
    }

    public static double trophyTierMultiplier(SkyBlockPlayer player, TrophyTier tier) {
        return switch (tier) {
            case DIAMOND -> RADIANT_FISHER.getMultiplier(player);
            case GOLD -> MIDAS_LURE.getMultiplier(player);
            default -> 1;
        };
    }

    /** Percent added to the additive damage bonus against {@code mob}. */
    public static double additiveDamage(SkyBlockPlayer player, SkyBlockMob mob) {
        return isSpider(mob) ? BANE.getValue(player) : 0;
    }

    /** Flat damage added to the melee hit or arrow that is about to land. */
    public static double openingDamage(SkyBlockPlayer player, SkyBlockMob mob) {
        return isEnder(mob) && mob.getHitsBy(player.getUuid()) == 0 ? ONE_PUNCH.getValue(player) : 0;
    }

    public static double incomingDamageMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        return isSpider(mob) ? 1 - VERMIN_CONTROL.getValue(player) / 100 : 1;
    }

    public static void onMobKilled(SkyBlockPlayer player, SkyBlockMob mob) {
        double mana = isEnder(mob) ? RECHARGE.getValue(player) : 0;
        if (mana > 0) player.setMana((float) Math.min(player.getMaxMana(), player.getMana() + mana));
    }

    private static boolean isSpider(SkyBlockMob mob) {
        return mob.getEntityType() == EntityType.SPIDER || mob.getEntityType() == EntityType.CAVE_SPIDER;
    }

    private static boolean isEnder(SkyBlockMob mob) {
        return mob.getEntityType() == EntityType.ENDERMAN || mob.getEntityType() == EntityType.ENDERMITE;
    }

    private static DatapointMapStringLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.ESSENCE_PERKS, DatapointMapStringLong.class);
    }
}
