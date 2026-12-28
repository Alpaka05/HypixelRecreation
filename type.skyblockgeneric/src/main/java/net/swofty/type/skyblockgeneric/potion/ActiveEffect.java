package net.swofty.type.skyblockgeneric.potion;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import org.jetbrains.annotations.Nullable;

import static net.swofty.commons.StringUtility.decimalify;

/** A potion effect at a level, with what the brew it was made with adds to it. */
public record ActiveEffect(PotionEffectType type, int level, @Nullable Brew brew, long remainingMs) {
    private static final double DR_PAPER_ABSORPTION = 75;
    private static final double VIKING_TEAR_WISDOM = 10;

    public ActiveEffect(PotionEffectType type, int level) {
        this(type, level, null);
    }

    public ActiveEffect(PotionEffectType type, int level, @Nullable Brew brew) {
        this(type, level, brew, 0);
    }

    public ActiveEffect {
        if (brew != null && !brew.getPotions().contains(type)) brew = null;
    }

    public ActiveEffect withRemaining(long milliseconds) {
        return new ActiveEffect(type, level, brew, milliseconds);
    }

    public ItemStatistics statistics() {
        ItemStatistics statistics = type.getStatistics(level);
        if (brew == null) return statistics;
        return switch (brew) {
            case CHEAP_COFFEE -> plus(statistics, ItemStatistic.SPEED, 5);
            case DECENT_COFFEE -> plus(statistics, ItemStatistic.SPEED, 8);
            case BLACK_COFFEE -> plus(statistics, ItemStatistic.SPEED, 12);
            case SLAYER_ENERGY_DRINK -> plus(statistics, ItemStatistic.DEFENSE, 5);
            case VIKING_TEAR -> plus(statistics, ItemStatistic.COMBAT_WISDOM, VIKING_TEAR_WISDOM);
            case TEPID_GREEN_TEA -> plus(statistics, ItemStatistic.DEFENSE,
                    statistics.getBase(ItemStatistic.DEFENSE) * 0.1);
            case KNOCKOFF_COLA -> plus(statistics, ItemStatistic.STRENGTH,
                    statistics.getBase(ItemStatistic.STRENGTH) * 0.05);
            case PULPOUS_ORANGE_JUICE -> plus(statistics, ItemStatistic.HEALTH_REGENERATION,
                    statistics.getBase(ItemStatistic.HEALTH_REGENERATION) * 0.05);
            default -> statistics;
        };
    }

    public double absorption() {
        double absorption = type.getAbsorption(level) * (brew == Brew.PULPOUS_ORANGE_JUICE ? 1.05 : 1);
        return brew == Brew.DR_PAPER ? absorption + DR_PAPER_ABSORPTION : absorption;
    }

    public double healingPerSecond() {
        return type.getHealingPerSecond(level) * (brew == Brew.PULPOUS_ORANGE_JUICE ? 1.05 : 1);
    }

    public double manaPerSecond() {
        return type.getManaPerSecond(level) * (brew == Brew.BITTER_ICE_TEA ? 1.2 : 1);
    }

    public double staminaHealth() {
        return type.getStaminaHealAmount(level) * (brew == Brew.PULPOUS_ORANGE_JUICE ? 1.05 : 1);
    }

    public double staminaMana() {
        return type.getStaminaManaBoost(level) * (brew == Brew.BITTER_ICE_TEA ? 1.2 : 1);
    }

    public double bowDamagePercent() {
        double percent = type.getBowDamagePercent(level);
        return brew == Brew.TUTTI_FRUTTI_POISON ? percent + 5 : percent;
    }

    public double experienceOrbPercent() {
        if (type != PotionEffectType.EXPERIENCE) return 0;
        double percent = 5.0 * level * (brew == Brew.BITTER_ICE_TEA ? 1.2 : 1);
        return brew == Brew.VIKING_TEAR ? percent + 20 : percent;
    }

    public String description() {
        ItemStatistics statistics = statistics();
        String text = switch (type) {
            case SPEED -> "Grants <a>+%s <f>Speed<7>.".formatted(value(statistics, ItemStatistic.SPEED));
            case STRENGTH -> "Increases <c>Strength <7>by <a>%s<7>.".formatted(value(statistics, ItemStatistic.STRENGTH));
            case CRITICAL -> "Increases <9>Crit Chance <7>by <a>%s%% <7>and <9>Crit Damage <7>by <a>%s%%<7>.".formatted(
                    value(statistics, ItemStatistic.CRITICAL_CHANCE), value(statistics, ItemStatistic.CRITICAL_DAMAGE));
            case HASTE -> "Grants <a>+%s <6>Mining Speed<7>.".formatted(value(statistics, ItemStatistic.MINING_SPEED));
            case REGENERATION -> "Grants <c>+%s Health Regen<7>.".formatted(
                    value(statistics, ItemStatistic.HEALTH_REGENERATION));
            case RESISTANCE -> "Increases <a>Defense <7>by <a>+%s<7>.".formatted(value(statistics, ItemStatistic.DEFENSE));
            case MANA -> "Grants <b>+%s ✎ Mana <7>per second.".formatted(decimalify(manaPerSecond(), 1));
            case ABSORPTION -> "Grants <a>+%s <7>of absorption.".formatted(decimalify(absorption(), 1));
            case ARCHERY -> "Increases bow damage by <a>%s%%<7>.".formatted(decimalify(bowDamagePercent(), 1));
            case SPELUNKER -> "Grants <a>%s <6>Mining Fortune<7>.".formatted(value(statistics, ItemStatistic.MINING_FORTUNE));
            case MAGIC_FIND -> "Gain <b>+%s Magic Find<7>.".formatted(value(statistics, ItemStatistic.MAGIC_FIND));
            case PET_LUCK -> "Gain <d>+%s Pet Luck<7>.".formatted(value(statistics, ItemStatistic.PET_LUCK));
            case TRUE_RESISTANCE -> "Gain <f>+%s True Defense<7>.".formatted(value(statistics, ItemStatistic.TRUE_DEFENSE));
            case SPIRIT -> "Grants <a>+%s <f>Speed <7>and <a>+%s%% <9>Crit Damage<7>.".formatted(
                    value(statistics, ItemStatistic.SPEED), value(statistics, ItemStatistic.CRITICAL_DAMAGE));
            case ADRENALINE -> "Grants <a>+%s <7>of absorption and <a>+%s <f>Speed<7>.".formatted(
                    decimalify(absorption(), 1), value(statistics, ItemStatistic.SPEED));
            case AGILITY -> "Grants <a>+%s <f>Speed <7>and increases the chance for mob attacks to miss by <a>%s%%<7>."
                    .formatted(value(statistics, ItemStatistic.SPEED), decimalify(type.getDodgeChance(level), 1));
            case DODGE -> "Mob attacks have a <a>%s%% <7>chance to miss.".formatted(decimalify(type.getDodgeChance(level), 1));
            case EXPERIENCE -> "Gain <a>%s%% <7>more experience orbs.".formatted(decimalify(experienceOrbPercent(), 1));
            case BURNING -> "Increases the duration of fire damage that you inflict on enemies by <a>%d%%<7>.".formatted(5 * level);
            case RABBIT -> "Grants <a>Jump Boost %s <7>and <a>+%s <f>Speed<7>.".formatted(
                    "I".repeat(type.getVanillaAmplifier(level) + 1), value(statistics, ItemStatistic.SPEED));
            case KNOCKBACK -> "Damaging enemies deals <a>%d%% <7>more knockback.".formatted(20 * level);
            case STUN -> "When applied to yourself, your hits have a <a>%s%% <7>chance to stun enemies for <a>1s<7>. When splashed, enemies are stunned for <a>%ss<7>."
                    .formatted(decimalify(type.getStunChance(level), 1), decimalify(0.75 + 0.25 * level, 2));
            case HEALING -> "Heals for <c>+%s❤ <7>every second.".formatted(decimalify(healingPerSecond(), 1));
            case DAMAGE -> "Instantly deals <c>%s <7>damage.".formatted(decimalify(type.getInstantDamageAmount(level), 1));
            case STAMINA -> "Instantly heals for <c>+%s❤ <7>and grants a <b>%s ✎ Mana <7>boost.".formatted(
                    decimalify(staminaHealth(), 1), decimalify(staminaMana(), 1));
            case DUNGEON -> "Grants " + String.join(", ", PotionEffectType.dungeonParts(level).stream()
                    .map(part -> "<a>" + part.type().getLevelDisplay(part.level()) + "<7>").toList()) + ".";
            case JERRY_CANDY -> "Increases a bunch of stats!";
            case WISPS_ICE_FLAVORED_WATER -> "Gain <c>+10 Health Regen <7>and <f>+25 True Defense<7>.";
            case SMOLDERING_POLARIZATION -> "Grants <3>+10☯ Combat Wisdom <7>against Blazes and pacifies nearby Blazes while fighting <4>Inferno Demonlord<7>.";
            case POISON -> "Deals <c>%s <7>damage per second.".formatted(decimalify(type.getPoisonDamagePerSecond(level), 1));
            case WEAKNESS -> "Reduces <c>Damage <7>when attacking enemies by <c>%s<7>.".formatted(
                    decimalify(-statistics.getBase(ItemStatistic.DAMAGE), 1));
            case SLOWNESS -> "Removes <c>%s <f>Speed<7>.".formatted(decimalify(-statistics.getBase(ItemStatistic.SPEED), 1));
            case VENOMOUS -> "Grants <c>%s <f>Speed <7>and deals <c>%s <7>damage per second.".formatted(
                    value(statistics, ItemStatistic.SPEED), decimalify(type.getPoisonDamagePerSecond(level), 1));
            case BLINDNESS -> "Grants blindness to the affected player.";
            case WOUNDED -> "Reduces <c>%s%% <7>of healing.".formatted(decimalify(type.getHealingReductionPercent(level), 1));
            case FIRE_RESISTANCE -> "Receive <a>10% <7>reduced damage from <c>fire <7>and <c>lava<7>.";
            case NIGHT_VISION -> "Grants greater visibility at night.";
            case WATER_BREATHING -> "Grants a <a>%s%% <7>chance of not taking drowning damage.".formatted(
                    value(statistics, ItemStatistic.RESPIRATION));
            case JUMP_BOOST -> "Increases your jump height.";
            case INVISIBILITY -> "Grants invisibility from players and mobs.";
            case ALCHEMY_XP_BOOST -> wisdom(statistics, ItemStatistic.ALCHEMY_WISDOM);
            case COMBAT_XP_BOOST -> wisdom(statistics, ItemStatistic.COMBAT_WISDOM);
            case ENCHANTING_XP_BOOST -> wisdom(statistics, ItemStatistic.ENCHANTING_WISDOM);
            case FARMING_XP_BOOST -> wisdom(statistics, ItemStatistic.FARMING_WISDOM);
            case FISHING_XP_BOOST -> wisdom(statistics, ItemStatistic.FISHING_WISDOM);
            case FORAGING_XP_BOOST -> wisdom(statistics, ItemStatistic.FORAGING_WISDOM);
            case MINING_XP_BOOST -> wisdom(statistics, ItemStatistic.MINING_WISDOM);
            case COLD_RESISTANCE -> "Gain <b>+%s Cold Resistance<7>.".formatted(
                    value(statistics, ItemStatistic.COLD_RESISTANCE));
            case HARVEST_HARBINGER -> "Grants <6>+50 Farming Fortune<7>.";
            case AWKWARD, THICK, MUNDANE, WATER -> "No effect.";
        };
        return Text.parseLenient("<7>" + text).serialize();
    }

    private static ItemStatistics plus(ItemStatistics statistics, ItemStatistic statistic, double amount) {
        return ItemStatistics.add(statistics, ItemStatistics.builder().withBase(statistic, amount).build());
    }

    private static String value(ItemStatistics statistics, ItemStatistic statistic) {
        return decimalify(statistics.getBase(statistic), 1);
    }

    private static String wisdom(ItemStatistics statistics, ItemStatistic statistic) {
        return "Grants <3>+%s☯ %s<7>.".formatted(value(statistics, statistic), statistic.getDisplayName());
    }
}
