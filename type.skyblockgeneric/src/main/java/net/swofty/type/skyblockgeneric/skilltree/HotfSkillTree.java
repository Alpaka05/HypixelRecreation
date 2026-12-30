package net.swofty.type.skyblockgeneric.skilltree;

import java.util.ArrayList;
import java.util.List;

import static net.swofty.type.skyblockgeneric.skilltree.TreeNodeDefinition.NodeRenderContext;
import static net.swofty.type.skyblockgeneric.skilltree.TreeNodeDefinition.NodeValue;

public final class HotfSkillTree {
    private static final String HEAD_TEXTURE = "5ef539b165125cfa46b06ffb9659e7cf89084bbd3ede1b314edc8f443343d61c";
    private static final int[] CENTER_SKYBLOCK_XP = {25, 35, 50, 65, 75};

    private HotfSkillTree() {
    }

    public static SkillTreeDefinition create() {
        return new SkillTreeDefinition(SkillTreeType.HOTF, "Heart of the Forest", HEAD_TEXTURE, 7, nodes(), tiers());
    }

    private static List<TreeNodeDefinition> nodes() {
        return List.of(
                perk("sweep", "Sweep", 3, 7, 50).cost(3).value("stat", level(1))
                        .lore("<7>Increase <stat:sweep> <7>by <a>{stat}<7>.").build(),

                perk("damage_boost", "Damage Boost", 1, 6, 1).ability()
                        .value("cooldown", context -> cooldown(HotfAbilityService.DAMAGE_BOOST, context))
                        .lore("<6>Axe Ability: Damage Boost", "<7>Your axe deals double <c>❁ Damage <7>to",
                                "<7>creatures on <2>Galatea <7>for <a>10s<7>.", "<8>Cooldown: <a>{cooldown}s").build(),
                perk("luck_of_the_forest", "Luck of the Forest", 2, 6, 40).cost(3.07).value("stat", level(0.5))
                        .lore("<7>Tree Gifts grant <a>{stat}% <7>more loot.").build(),
                perk("foraging_fortune", "Foraging Fortune", 3, 6, 50).cost(3.05).value("stat", level(3))
                        .lore("<7>Increase <stat:foraging_fortune> <7>by <a>{stat}<7>.").build(),
                perk("collector", "Collector", 4, 6, 50).cost(2.9).value("stat", level(2))
                        .lore("<7>Berries and Island Resources have", "<7>a <a>{stat}% <7>chance to drop double",
                                "<7>resource.").build(),
                perk("axe_toss", "Axe Toss", 5, 6, 1).ability()
                        .value("cooldown", context -> cooldown(HotfAbilityService.AXE_TOSS, context))
                        .lore("<6>Axe Ability: Axe Toss", "<7>Throwing your Axe has no <stat:sweep>",
                                "<7>penalty for <a>10s<7>.", "<8>Cooldown: <a>{cooldown}s").build(),

                perk("deep_waters", "Deep Waters", 1, 5, 50).cost(2.9).value("stat", level(1))
                        .lore("<7>You gain <a>{stat} <stat:pressure_resistance><7>.").build(),
                perk("hunters_luck", "Hunter's Luck", 3, 5, 50).cost(3.2).value("stat", level(1))
                        .lore("<7>You gain <a>{stat} <stat:hunter_fortune><7>.").build(),
                perk("galateas_might", "Galatea's Might", 5, 5, 50).cost(3.2).value("stat", level(0.5))
                        .lore("<7>Grants <a>+{stat}% <c>Combat Stats <7>on", "<2>Foraging Islands<7>.").build(),

                perk("lottery", "Lottery", 0, 4, 1)
                        .lore("<7>Every SkyBlock day, you receive a", "<7>random effect.", "", "<7>Possible Buffs",
                                "<8> ■ <7>" + LotteryBuff.FIG_FORTUNE.getDescription(),
                                "<8> ■ <7>" + LotteryBuff.MANGROVE_FORTUNE.getDescription(),
                                "<8> ■ <7>" + LotteryBuff.HELIX_FORTUNE.getDescription(),
                                "<8> ■ <7>" + LotteryBuff.SWEEP.getDescription()).build(),
                perk("foraging_madness", "Foraging Madness", 1, 4, 1)
                        .lore("<7>Increase <stat:sweep> <7>by <a>10<7> and", "<stat:foraging_fortune> <7>by <a>50<7>.").build(),
                perk("iron_lungs", "Iron Lungs", 2, 4, 50).cost(2.9).value("stat", level(1))
                        .lore("<7>Grants <3>+{stat} <stat:respiration><7>.").build(),
                perk("250_gifts", "250 Gifts", 3, 4, 40).cost(3.07).value("stat", level(1))
                        .lore("<7>Your first <a>250 <7>Tree Gifts of the day", "<7>grant <a>{stat}% <7>more loot and <a>20 <7>extra",
                                "<3>Forest Whispers<7>.").build(),
                perk("daily_wishes", "Daily Wishes", 4, 4, 100).cost(level -> 218L + 18L * level).value("stat", level(200))
                        .lore("<7>You gain <a>{stat} <3>Forest Whispers", "<7>from the first type of log you cut on",
                                "<2>Galatea <7>every day.").build(),
                perk("early_bird", "Early Bird", 5, 4, 1)
                        .lore("<7>Increase <stat:sweep> <7>by <a>20<7> and", "<stat:foraging_fortune> <7>by <a>100<7> for the",
                                "<7>first <a>250 <7>trees cut every day.").build(),
                perk("precision_cutting", "Precision Cutting", 6, 4, 1)
                        .lore("<7>A particle appears on every nearby", "<7>tree. Cutting the marked log grants",
                                "<7>you <a>+10 <stat:sweep> <7>on that hit.").build(),

                perk("tree_whisperer", "Tree Whisperer", 1, 3, 1)
                        .lore("<7>Tree Gifts give <a>+200 <3>Forest Whispers<7>.").build(),
                perk(HotfService.CENTER, "Center of the Forest", 3, 3, 5)
                        .costs(0, 50_000, 100_000, 200_000, 300_000).customLore(HotfSkillTree::centerLore).build(),
                perk("free_trial", "Free Trial", 5, 3, 1)
                        .lore("<7>The first <2>Tree Gift <7>you obtain every", "<7>day will contain a <2>Basic Safari Ticket<7>.").build(),

                perk("homing_axe", "Homing Axe", 0, 2, 1)
                        .lore("<7>Your Throwing Axes gain permanent", "<7>homing abilities towards trees on", "<2>Galatea<7>.").build(),
                perk("forest_fisher", "Forest Fisher", 1, 2, 40).cost(3.07)
                        .value("statFishingSpeed", base(5, 0.5)).value("statSeaCreatureChance", base(1, 0.1))
                        .lore("<7>Grants <b>+{statFishingSpeed} <stat:fishing_speed><7> and",
                                "<3>+{statSeaCreatureChance} <stat:sea_creature_chance><7> while on", "<2>Foraging Islands<7>.").build(),
                perk("strength_boost", "Strength Boost", 2, 2, 50).cost(3.1).value("stat", level(2))
                        .lore("<7>Increase <stat:strength> <7>by <a>{stat}<7> while on", "<2>Foraging Islands<7>.").build(),
                perk("starlyn_supreme", "Starlyn Supreme", 3, 2, 100).cost(2.6).value("stat", level(0.2))
                        .lore("<7>Gain <a>+{stat}% <7>more points towards", "<d>Starlyn Contests<7>.").build(),
                perk("speed_boost", "Speed Boost", 4, 2, 50).cost(3.1).value("stat", level(1))
                        .lore("<7>Increase <stat:speed> <7>by <a>{stat}<7> while on", "<2>Foraging Islands<7>.").build(),
                perk("efficient_forager", "Efficient Forager", 5, 2, 100).cost(2.6).value("stat", base(5, 0.1))
                        .lore("<7>Grants <3>+{stat} <stat:foraging_wisdom><7>.").build(),
                perk("maniac_slicer", "Maniac Slicer", 6, 2, 1).ability()
                        .value("cooldown", context -> cooldown(HotfAbilityService.MANIAC_SLICER, context))
                        .value("duration", context -> String.valueOf(HotfAbilityService.durationSeconds(
                                HotfAbilityService.MANIAC_SLICER, HotfPerks.abilityLevel(context.coreLevel()))))
                        .lore("<6>Axe Ability: Maniac Slicer", "<7>Throwing your axe consumes <a>100%", "<7>of your total mana. You gain <2>1",
                                "<stat:sweep> <7>for every <b>100 Mana <7>used, for", "<a>{duration} <7>seconds.",
                                "<8>Cooldown: <a>{cooldown}s").build(),

                halfPerk("half_empty", "Half Empty", 1, "Half Full"),
                perk("ricochet", "Ricochet", 3, 1, 10).cost(5.5).value("stat", level(1))
                        .lore("<7>Your Axe has a <a>{stat}% <7>chance to bounce", "<7>to a nearby tree when thrown.").build(),
                halfPerk("half_full", "Half Full", 5, "Half Empty"),

                perk("monster_hunter", "Monster Hunter", 0, 0, 1)
                        .lore("<7>Hunting a <a>Critter <7>grants <a>+25", "<3>Forest Whispers <7>while on the", "<2>Moonglade Marsh<7>.").build(),
                perk("forest_speed", "Forest Speed", 1, 0, 50).cost(3.4).value("stat", level(0.2))
                        .lore("<7>Gain <a>{stat}% <7>of your total <stat:speed> <7>as", "<stat:foraging_fortune> <7>and <stat:sweep><7>.",
                                "<8>(Caps at 500 Speed).").build(),
                perk("essence_fortune", "Essence Fortune", 2, 0, 50).cost(3.2).value("stat", level(0.5))
                        .lore("<7>Every time you obtain <d>Forest", "<d>Essence<7>, there is a <a>{stat}%<7> chance for", "<7>it to double.").build(),
                perk("timber", "Timber", 3, 0, 10).cost(level -> (long) Math.pow(level + 8, 5)).value("stat", level(0.1))
                        .lore("<7>Grants <4>{stat} Timber<7>.").build(),
                perk("two_for_one", "Two For One", 4, 0, 100).cost(2.45).value("stat", level(0.25))
                        .lore("<7>Grants a <a>+{stat}% <7>chance to fell the", "<7>entire <a>Tree <7>when cutting it!").build(),
                perk("forest_strength", "Forest Strength", 5, 0, 50).cost(3.4).value("stat", level(0.1))
                        .lore("<7>Gain <a>{stat}% <7>of your total <stat:strength>", "<7>as <stat:foraging_fortune> <7>and",
                                "<stat:sweep><7>. <8>(Caps at 1,000 Strength).").build(),
                perk("beekeeper", "Beekeeper", 6, 0, 1)
                        .lore("<7>Possible Buffs", "<8> ■ <6>Honeyhives <7>refill <a>20% <7>faster.",
                                "<8> ■ <a>Trees <7>lathered with <6>Honeycomb", "    <7>attract <a>Critters <a>20% <7>faster.",
                                "<8> ■ <7>Gain <a>2x <6>Honeycomb <7>from <6>Honeyhives", "    <7>and <a>Trees <7>lathered with <6>Honeycomb<7>.",
                                "<8> ■ <a>Trees <7>lathered with <6>Honeycomb <7>have", "    <7>a <a>25% <7>chance to attract a second",
                                "    <a>Critter<7>.").build()
        );
    }

    private static TreeNodeDefinition halfPerk(String id, String name, int x, String counterpart) {
        return perk(id, name, x, 1, 25).cost(4.1).value("statFortune", level(2)).value("statSweep", level(1))
                .lore("<7>Gain <6>+{statFortune} <stat:foraging_fortune> <7>and", "<2>+{statSweep} <stat:sweep> <7>for each player on",
                        "<7>your current island with " + counterpart, "<7>enabled. <8>(Capped at 5 players).").build();
    }

    private static TreeNodeDefinition.Builder perk(String id, String name, int x, int y, int maxLevel) {
        return TreeNodeDefinition.builder(id, name, x, y, maxLevel).powder(TreePowder.FOREST_WHISPERS);
    }

    private static NodeValue level(double perLevel) {
        return base(0, perLevel);
    }

    private static NodeValue base(double base, double perLevel) {
        return context -> HotmSkillTree.number(base + context.level() * perLevel);
    }

    private static String cooldown(String ability, NodeRenderContext context) {
        return String.valueOf(HotfAbilityService.cooldownSeconds(ability, HotfPerks.abilityLevel(context.coreLevel())));
    }

    private static List<String> centerLore(NodeRenderContext context) {
        int level = context.level();
        List<String> lines = new ArrayList<>();
        if (level > 1) lines.add("<8>+<c>1 Axe Ability Level");
        if (level > 2) {
            lines.add("<8>+<2>5% <stat:sweep><7>.");
            lines.add("<3>+20 Forest Whispers <7>per <a>Fig<7> and <2>Mangrove <7>Tree Gift.");
            lines.add("<3>+2 Forest Whispers <7>per <a>Fig<7> and <2>Mangrove <7>log cut.");
        }
        if (level > 3) lines.add("<8>+<d>5 <stat:tracking> <7>on <2>Tree Gifts<7>.");
        lines.add("<8>+<a>" + HotfPerks.bonusTokens(level) + " Token of the Forest");
        int experience = 0;
        for (int index = 0; index < level; index++) experience += CENTER_SKYBLOCK_XP[index];
        lines.add("<8>+<b>" + experience + " SkyBlock XP");
        return lines;
    }

    public static int[] centerSkyBlockXp() {
        return CENTER_SKYBLOCK_XP.clone();
    }

    private static List<TreeTierDefinition> tiers() {
        return List.of(
                tier(1, 0, 1, 35), tier(2, 3_000, 2, 45), tier(3, 12_000, 2, 60), tier(4, 37_000, 2, 75),
                tier(5, 97_000, 2, 90), tier(6, 197_000, 2, 110), tier(7, 347_000, 2, 130), tier(8, 547_000, 2, 180));
    }

    private static TreeTierDefinition tier(int tier, long experience, int tokens, int skyBlockXp) {
        return new TreeTierDefinition(tier, experience, tokens, 0, skyBlockXp,
                List.of("+" + tokens + " Token of the Forest", "+" + skyBlockXp + " SkyBlock XP"));
    }
}
