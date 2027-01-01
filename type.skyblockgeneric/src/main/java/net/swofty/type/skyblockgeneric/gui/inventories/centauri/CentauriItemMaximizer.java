package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.swofty.commons.skyblock.item.reforge.ReforgeType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeGemData;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeHotPotatoBookData;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent;
import net.swofty.type.skyblockgeneric.item.components.HotPotatoableComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgableComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.set.effects.CrownOfAvariceOverindulgenceEffect;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CentauriItemMaximizer {
    private static final Set<ReforgeType> COMBAT_GEAR = Set.of(ReforgeType.SWORDS, ReforgeType.BOWS, ReforgeType.ARMOR, ReforgeType.EQUIPMENT);
    private static final ItemStatistic[] MELEE_STATISTICS = {ItemStatistic.DAMAGE, ItemStatistic.STRENGTH,
            ItemStatistic.CRITICAL_CHANCE, ItemStatistic.CRITICAL_DAMAGE};
    private static final Map<ReforgeType, String> ENDGAME_REFORGES = Map.of(ReforgeType.ARMOR, "Ancient",
            ReforgeType.SWORDS, "Fabled", ReforgeType.EQUIPMENT, "Strengthened");

    private CentauriItemMaximizer() {}

    public static int maximize(SkyBlockPlayer player, SkyBlockItem item) {
        return maximize(player, item, Gemstone.JASPER);
    }

    /** @param gemstone what goes into every empty slot that takes it */
    static int maximize(SkyBlockPlayer player, SkyBlockItem item, Gemstone gemstone) {
        int applied = 0;
        applied += maximizeEnchantments(player, item);
        applied += maximizePotatoBooks(item);
        applied += maximizeGemstones(item, gemstone);
        applied += maximizeStars(item);
        applied += applyBestReforge(item);
        applied += maximizePet(item);
        applied += feedCrown(item);

        ItemAttributeHandler handler = item.getAttributeHandler();
        if (handler.getRarity().isCanReforge() && !handler.isRecombobulated()) {
            handler.setRecombobulated(true);
            applied++;
        }
        return applied + maximizeModifiers(item);
    }

    private static int maximizeModifiers(SkyBlockItem item) {
        int applied = 0;
        for (ItemModifier modifier : ItemModifier.values()) {
            if (modifier.getGroup() == ItemModifier.Group.ENRICHMENT || modifier.getGroup() == ItemModifier.Group.POWER_SCROLL) continue;
            while (modifier.canApplyTo(item)) {
                modifier.applyTo(item);
                applied++;
            }
        }
        return applied;
    }

    private static int maximizeEnchantments(SkyBlockPlayer player, SkyBlockItem item) {
        if (!item.hasComponent(EnchantableComponent.class)) return 0;
        var itemGroups = item.getComponent(EnchantableComponent.class).getEnchantItemGroups();
        if (item.getAttributeHandler().hasEnchantment(EnchantmentType.ONE_FOR_ALL)) return 0;
        int applied = 0;

        for (EnchantmentType type : EnchantmentType.values()) {
            if (type.getEnch().getGroups().stream().noneMatch(itemGroups::contains)) continue;
            if (type.getEnch() instanceof ConflictingEnch conflicting && conflicting.getConflictingEnchantments().stream()
                    .anyMatch(item.getAttributeHandler()::hasEnchantment)) continue;
            int maximumLevel = type.getEnch().getLevelsToApply(player).maximumLevel();
            var current = item.getAttributeHandler().getEnchantment(type);
            if (current != null && current.level() >= maximumLevel) continue;
            if (current == null && (type.isUltimate() || conflictsWithPresent(item, type))) continue;

            item.getAttributeHandler().applyEnchantment(new SkyBlockEnchantment(type, maximumLevel));
            applied++;
        }
        return applied;
    }

    private static boolean conflictsWithPresent(SkyBlockItem item, EnchantmentType type) {
        return item.getAttributeHandler().getEnchantments().map(SkyBlockEnchantment::type)
                .anyMatch(present -> conflicts(type, present) || conflicts(present, type));
    }

    private static boolean conflicts(EnchantmentType type, EnchantmentType other) {
        return type.getEnch() instanceof ConflictingEnch conflicting && conflicting.getConflictingEnchantments().contains(other);
    }

    private static int maximizeStars(SkyBlockItem item) {
        if (!item.hasComponent(UpgradesComponent.class)) return 0;
        int maximum = item.getComponent(UpgradesComponent.class).getLevels().stream()
                .mapToInt(UpgradesComponent.UpgradeLevel::level).max().orElse(0);
        int missing = maximum - item.getAttributeHandler().getUpgradeLevel();
        if (missing <= 0) return 0;
        item.getAttributeHandler().setUpgradeLevel(maximum);
        return missing;
    }

    /**
     * Keeps a chosen reforge. Otherwise melee gear gets what the endgame uses, bows the one with
     * the most melee statistics and tools the one with the most of any.
     */
    private static int applyBestReforge(SkyBlockItem item) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        if (!item.hasComponent(ReforgableComponent.class) || handler.getReforge() != null
                || !handler.getRarity().isCanReforge()) return 0;
        int level = handler.getRarity().ordinal() + 1;
        ReforgeType type = item.getComponent(ReforgableComponent.class).getReforgeType();
        ItemStatistic[] rated = COMBAT_GEAR.contains(type) ? MELEE_STATISTICS : ItemStatistic.values();
        Reforge best = ENDGAME_REFORGES.containsKey(type) ? ReforgeLoader.getReforge(ENDGAME_REFORGES.get(type))
                : ReforgeLoader.getReforgesForType(type).stream()
                .max(Comparator.comparingDouble(reforge -> totalStatistics(reforge, level, rated))).orElse(null);
        if (best == null) return 0;
        handler.setReforge(best);
        return 1;
    }

    private static double totalStatistics(Reforge reforge, int level, ItemStatistic[] rated) {
        ItemStatistics statistics = reforge.getAfterCalculation(ItemStatistics.empty(), level);
        return Arrays.stream(rated).mapToDouble(statistics::getOverall).sum();
    }

    private static int maximizePet(SkyBlockItem item) {
        if (!item.hasComponent(PetComponent.class)) return 0;
        ItemAttributePetData.PetData pet = item.getAttributeHandler().getPetData();
        Rarity rarity = item.getAttributeHandler().getRarity();
        if (pet.isMaxLevel(rarity)) return 0;
        pet.setLevel(item.getComponent(PetComponent.class).getMaxLevel(), rarity);
        return 1;
    }

    private static int feedCrown(SkyBlockItem item) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        if (handler.getPotentialType() != ItemType.CROWN_OF_AVARICE
                || handler.getCoinsConsumed() >= CrownOfAvariceOverindulgenceEffect.MAX_COINS_CONSUMED) return 0;
        handler.setCoinsConsumed(CrownOfAvariceOverindulgenceEffect.MAX_COINS_CONSUMED);
        return 1;
    }

    private static int maximizePotatoBooks(SkyBlockItem item) {
        if (!item.hasComponent(HotPotatoableComponent.class)) return 0;
        HotPotatoableComponent component = item.getComponent(HotPotatoableComponent.class);
        ItemAttributeHotPotatoBookData.HotPotatoBookData data = item.getAttributeHandler().getHotPotatoBookData();
        int applied = 0;

        for (var entry : component.getApplicableItems().entrySet()) {
            int missing = entry.getValue() - data.getAmount(entry.getKey());
            if (missing <= 0) continue;
            data.addAmount(entry.getKey(), missing);
            applied += missing;
        }
        data.setPotatoType(component.getPotatoType());
        item.getAttributeHandler().setHotPotatoBookData(data);
        return applied;
    }

    private static int maximizeGemstones(SkyBlockItem item, Gemstone preferred) {
        if (!item.hasComponent(GemstoneComponent.class)) return 0;
        GemstoneComponent component = item.getComponent(GemstoneComponent.class);
        ItemAttributeGemData.GemData data = item.getAttributeHandler().getGemData();
        int applied = 0;

        for (int index = 0; index < component.getSlots().size(); index++) {
            List<Gemstone> valid = component.getSlots().get(index).slot().getValidGemstones();
            ItemAttributeGemData.GemData.GemSlots current = data.getGem(index);
            Gemstone gemstone = current == null ? null : Gemstone.getFromItemType(current.getFilledWith());
            if (gemstone == null) gemstone = valid.contains(preferred) ? preferred : valid.getFirst();
            ItemType perfectGem = gemstone.getItem().getLast();
            if (current == null) {
                data.putGem(new ItemAttributeGemData.GemData.GemSlots(index, perfectGem, true));
                applied++;
            } else {
                if (!current.isUnlocked()) { current.setUnlocked(true); applied++; }
                if (current.getFilledWith() != perfectGem) { current.setFilledWith(perfectGem); applied++; }
            }
        }
        item.getAttributeHandler().setGemData(data);
        return applied;
    }
}
