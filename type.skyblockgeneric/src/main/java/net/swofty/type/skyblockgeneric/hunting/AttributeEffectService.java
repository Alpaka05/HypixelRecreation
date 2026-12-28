package net.swofty.type.skyblockgeneric.hunting;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHunting;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

import static net.swofty.type.skyblockgeneric.hunting.AttributeDefinition.*;

public final class AttributeEffectService {
    private AttributeEffectService() {
    }

    public static ItemStatistics statistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        DatapointHunting.HuntingData data = player.getHuntingData();
        if (data.getSyphoned().isEmpty()) return ItemStatistics.empty();
        ItemStatistics result = ItemStatistics.empty();
        for (AttributeDefinition definition : AttributeRegistry.values()) {
            int level = data.level(definition.id());
            if (level == 0 || !data.enabled(definition.id())) continue;
            for (AttributeEffect effect : definition.effects()) {
                if (effect.statistic() == null || !effect.appliesTo(enemy) || !active(effect.condition(), player)) continue;
                double value = effect.atLevel(level) * echoMultiplier(data, definition);
                result = effect.type() == EffectType.PERCENTAGE_STATISTIC_PER_LEVEL
                        ? result.addAdditive(effect.statistic(), value / 100D) : result.addBase(effect.statistic(), value);
            }
        }
        return result;
    }

    public static double value(DatapointHunting.HuntingData data, AttributeId id) {
        AttributeDefinition definition = AttributeRegistry.get(id);
        if (definition == null || !data.enabled(id.toString())) return 0;
        return definition.effects().stream().findFirst().map(effect -> effect.atLevel(data.level(id.toString()))
                * echoMultiplier(data, definition)).orElse(0D);
    }

    public static double value(SkyBlockPlayer player, String id) {
        return value(player.getHuntingData(), AttributeId.parse(id));
    }

    /** Percent added to the additive damage multiplier of a melee or ranged hit. */
    public static double additiveDamage(DatapointHunting.HuntingData data, SkyBlockMob mob, boolean ranged) {
        return value(data, AttributeId.parse(ranged ? "R30" : "E27")) + rulerDamage(data, mob);
    }

    /** The part of {@link #additiveDamage} that counts for abilities as well. */
    public static double rulerDamage(DatapointHunting.HuntingData data, SkyBlockMob mob) {
        return sumAgainst(data, mob, effect -> effect.type() == EffectType.DAMAGE_PER_LEVEL);
    }

    public static double resistanceDefense(DatapointHunting.HuntingData data, SkyBlockMob mob) {
        return sumAgainst(data, mob, effect -> effect.statistic() == ItemStatistic.DEFENSE);
    }

    private static double sumAgainst(DatapointHunting.HuntingData data, SkyBlockMob mob, Predicate<AttributeEffect> filter) {
        double sum = 0;
        for (AttributeDefinition definition : AttributeRegistry.values()) {
            for (AttributeEffect effect : definition.effects()) {
                if (effect.mobType() == null || !filter.test(effect) || !effect.appliesTo(mob)
                        || !data.enabled(definition.id())) continue;
                sum += effect.atLevel(data.level(definition.id())) * echoMultiplier(data, definition);
            }
        }
        return sum;
    }

    public static double hunterFortune(SkyBlockPlayer player, AttributeDefinition hunted) {
        double fortune = player.getStatistics().allStatistics().getOverall(ItemStatistic.HUNTER_FORTUNE);
        String karma = switch (hunted.rarity()) {
            case COMMON -> "C35";
            case UNCOMMON -> "U8";
            case RARE -> "R8";
            case EPIC -> "E5";
            case LEGENDARY -> null;
        };
        return fortune + (karma == null ? 0 : value(player.getHuntingData(), AttributeId.parse(karma)));
    }

    public static int fortunateAmount(SkyBlockPlayer player, AttributeDefinition hunted) {
        double fortune = hunterFortune(player, hunted);
        int amount = 1 + (int) (fortune / 100D);
        return ThreadLocalRandom.current().nextDouble() < fortune % 100D / 100D ? amount + 1 : amount;
    }

    private static boolean active(Condition condition, SkyBlockPlayer player) {
        if (condition == Condition.ALWAYS) return true;
        ServerType server = HypixelConst.getTypeLoader().getType();
        return switch (condition) {
            case ALWAYS -> true;
            case DAY ->
                    net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar.getHour() >= 6 && net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar.getHour() < 20;
            case NIGHT ->
                    net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar.getHour() < 6 || net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar.getHour() >= 20;
            case FORAGING_ISLAND -> server == ServerType.SKYBLOCK_GALATEA || server == ServerType.SKYBLOCK_THE_PARK;
            case FISHING_ISLAND ->
                    server == ServerType.SKYBLOCK_BACKWATER_BAYOU || server == ServerType.SKYBLOCK_JERRYS_WORKSHOP;
            case COMBAT_ISLAND ->
                    server == ServerType.SKYBLOCK_SPIDERS_DEN || server == ServerType.SKYBLOCK_THE_END || server == ServerType.SKYBLOCK_CRIMSON_ISLE;
            case END -> server == ServerType.SKYBLOCK_THE_END;
            case FROG_PET -> player.getPetData().getEnabledPet() != null
                    && player.getPetData().getEnabledPet().getAttributeHandler().getPotentialType() == ItemType.FROG_PET;
        };
    }

    /** Echo attributes strengthen a whole group of other attributes, and the Echo of Echoes strengthens them. */
    private static double echoMultiplier(DatapointHunting.HuntingData data, AttributeDefinition definition) {
        String echo = echoOf(definition);
        return echo == null ? 1 : 1 + rawValue(data, echo) * (1 + rawValue(data, "L6") / 100D) / 100D;
    }

    private static @Nullable String echoOf(AttributeDefinition definition) {
        String name = definition.name();
        if (name.startsWith("Echo of")) return null;
        if (definition.family() == AttributeFamily.ELEMENTAL) return "L44";
        if (name.endsWith(" Ruler")) return "E30";
        if (name.endsWith(" Resistance")) return "E6";
        if (name.endsWith(" Wisdom")) return "L7";
        if (name.startsWith("Unlimited ")) return "L42";
        if (name.endsWith(" Sharpening")) return "R61";
        if (name.startsWith("Hunter's ")) return "E32";
        return null;
    }

    private static double rawValue(DatapointHunting.HuntingData data, String id) {
        AttributeDefinition definition = AttributeRegistry.get(id);
        if (definition == null || !data.enabled(id)) return 0;
        return definition.effects().stream().findFirst().map(effect -> effect.atLevel(data.level(id))).orElse(0D);
    }
}
