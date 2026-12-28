package net.swofty.type.skyblockgeneric.item.set;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.effects.GuardingChestplateEffect;
import net.swofty.type.skyblockgeneric.item.set.effects.HollowSpiritEffect;
import net.swofty.type.skyblockgeneric.item.set.effects.SeaCreaturePeaceTreatyEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

public final class ArmorSetEffectDispatcher {
    private ArmorSetEffectDispatcher() {
    }

    public static float modifyIncomingDamage(SkyBlockPlayer player, SkyBlockMob mob, float damage) {
        damage *= GuardingChestplateEffect.multiplierFor(player);
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) damage = effect.modifyIncomingDamage(context, mob, damage);
            }
        }
        return (float) (damage * MagmaticArmor.damageTakenMultiplier(player, mob));
    }

    public static float modifyOutgoingDamage(SkyBlockPlayer player, SkyBlockMob mob, float damage) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) damage = effect.modifyOutgoingDamage(context, mob, damage);
            }
        }
        return (float) (damage * MagmaticArmor.damageDealtMultiplier(player, mob));
    }

    public static double additiveDamage(SkyBlockPlayer player, SkyBlockMob mob) {
        double[] percent = {0};
        forEachActive(player, (context, effect) -> percent[0] += effect.additiveDamage(context, mob));
        return percent[0];
    }

    public static int modifyManaCost(SkyBlockPlayer player, int manaCost) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) manaCost = effect.modifyManaCost(context, manaCost);
            }
        }
        return manaCost;
    }

    public static void onMeleeHit(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) effect.onMeleeHit(context, mob);
            }
        }
    }

    public static void onMobKill(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) effect.onMobKill(context, mob);
            }
        }
    }

    public static void onMobHit(SkyBlockPlayer player, SkyBlockMob mob, float damage, SetHitType hitType) {
        forEachActive(player, (context, effect) -> effect.onMobHit(context, mob, damage, hitType));
        HollowSpiritEffect.supportNearbyWearers(player);
    }

    public static void onSneak(SkyBlockPlayer player) {
        forEachActive(player, (context, effect) -> effect.onSneak(context));
    }

    public static void onSecond(SkyBlockPlayer player) {
        forEachActive(player, (context, effect) -> effect.onSecond(context));
    }

    public static void onFerocity(SkyBlockPlayer player, SkyBlockMob mob) {
        forEachActive(player, (context, effect) -> effect.onFerocity(context, mob));
    }

    public static void onTeleport(SkyBlockPlayer player) {
        forEachActive(player, (context, effect) -> effect.onTeleport(context));
    }

    public static boolean preventDeath(SkyBlockPlayer player) {
        boolean[] prevented = {false};
        forEachActive(player, (context, effect) -> prevented[0] = prevented[0] || effect.preventDeath(context));
        return prevented[0];
    }

    public static ItemStatistics getStatisticsAgainst(SkyBlockPlayer player, LivingEntity enemy) {
        ItemStatistics[] statistics = {ItemStatistics.empty()};
        forEachActive(player, (context, effect) ->
                statistics[0] = ItemStatistics.add(statistics[0], effect.getStatisticsAgainst(context, enemy)));
        return statistics[0];
    }

    public static double getKnockbackMultiplier(SkyBlockPlayer player) {
        double[] resistance = {0};
        forEachActive(player, (context, effect) -> resistance[0] += effect.getKnockbackResistance(context));
        return Math.max(0, 1 - resistance[0]);
    }

    public static double getSpeedCapBonus(SkyBlockPlayer player) {
        double[] bonus = {0};
        forEachActive(player, (context, effect) -> bonus[0] += effect.getSpeedCapBonus(context));
        return bonus[0];
    }

    public static double getArrowDamageMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        double[] multiplier = {1};
        forEachActive(player, (context, effect) -> multiplier[0] *= effect.getArrowDamageMultiplier(context, mob));
        return multiplier[0];
    }

    public static double getArrowSpeedMultiplier(SkyBlockPlayer player) {
        double[] multiplier = {1};
        forEachActive(player, (context, effect) -> multiplier[0] *= effect.getArrowSpeedMultiplier(context));
        return multiplier[0];
    }

    public static double getExtraArrowDamage(SkyBlockPlayer player) {
        double[] damage = {0};
        forEachActive(player, (context, effect) -> damage[0] = Math.max(damage[0], effect.getExtraArrowDamage(context)));
        return damage[0];
    }

    /** The stacks behind the health in the action bar, as in {@code 6,171/4,422❤  10ᝐ}. */
    public static Text getActionBarDisplay(SkyBlockPlayer player) {
        List<Text> displays = new ArrayList<>();
        forEachActive(player, (context, effect) -> {
            Text display = effect.getActionBarDisplay(context);
            if (!display.isEmpty()) displays.add(display);
        });
        return Text.join(Text.literal("  "), displays);
    }

    private static void forEachActive(SkyBlockPlayer player, BiConsumer<ArmorSetContext, ArmorSetEffect> action) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        if (wornItems.isEmpty()) return;
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            if (registry.getEffects().isEmpty()) continue;
            ArmorSetContext context = context(registry, player, wornItems);
            if (context.wornPieces() == 0) continue;
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) action.accept(context, effect);
            }
        }
    }

    public static boolean preventsSeaCreatures(SkyBlockPlayer player) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.values()) {
            ArmorSetContext context = context(registry, player, wornItems);
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect instanceof SeaCreaturePeaceTreatyEffect && effect.isActive(context)) return true;
            }
        }
        return false;
    }

    private static ArmorSetContext context(ArmorSetRegistry registry, SkyBlockPlayer player, Set<ItemType> wornItems) {
        return new ArmorSetContext(registry, player, wornItems, registry.getWornPieceCount(wornItems));
    }
}
