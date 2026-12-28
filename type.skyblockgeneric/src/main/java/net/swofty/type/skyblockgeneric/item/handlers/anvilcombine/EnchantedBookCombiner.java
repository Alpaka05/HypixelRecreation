package net.swofty.type.skyblockgeneric.item.handlers.anvilcombine;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Objects;

final class EnchantedBookCombiner {
    private EnchantedBookCombiner() {
    }

    static boolean isBook(SkyBlockItem item) {
        return item.getAttributeHandler().getPotentialType() == ItemType.ENCHANTED_BOOK;
    }

    /** The enchantments of the book that change the target, at the level the target ends up with. */
    static List<SkyBlockEnchantment> combine(SkyBlockItem target, SkyBlockItem book) {
        return book.getAttributeHandler().getEnchantments()
                .filter(enchantment -> fits(target, enchantment))
                .map(enchantment -> combine(target.getAttributeHandler().getEnchantment(enchantment.type()), enchantment))
                .filter(Objects::nonNull)
                .toList();
    }

    /** Combining two books is free. */
    static int getCost(SkyBlockItem target, SkyBlockItem book, SkyBlockPlayer player) {
        if (isBook(target)) return 0;
        return combine(target, book).stream()
                .mapToInt(enchantment -> enchantment.type().getApplyCost(enchantment.level(), player))
                .sum();
    }

    private static boolean fits(SkyBlockItem target, SkyBlockEnchantment enchantment) {
        if (isBook(target)) return true;
        return target.hasComponent(EnchantableComponent.class)
                && target.getComponent(EnchantableComponent.class).getEnchantItemGroups().stream()
                .anyMatch(enchantment.type().getEnch().getGroups()::contains);
    }

    private static SkyBlockEnchantment combine(SkyBlockEnchantment current, SkyBlockEnchantment added) {
        if (current == null || added.level() > current.level()) return added;
        if (added.level() < current.level()) return null;
        return added.level() < added.type().getEnch().getMaximumCombinedLevel()
                ? new SkyBlockEnchantment(added.type(), added.level() + 1) : null;
    }
}
