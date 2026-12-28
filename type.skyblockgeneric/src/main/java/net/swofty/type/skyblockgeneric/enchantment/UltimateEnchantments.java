package net.swofty.type.skyblockgeneric.enchantment;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/** The rules of ultimate enchantments: one per item, combined tier by tier from books, One For All alone on its item. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UltimateEnchantments {

    public static @Nullable SkyBlockEnchantment on(SkyBlockItem item) {
        return item.getAttributeHandler().getEnchantments()
                .filter(enchantment -> enchantment.type().isUltimate()).findFirst().orElse(null);
    }

    /** The level of the enchantment on the item, or 0. */
    public static int levelOn(SkyBlockItem item, EnchantmentType type) {
        SkyBlockEnchantment enchantment = item.getAttributeHandler().getEnchantment(type);
        return enchantment == null ? 0 : enchantment.level();
    }

    public static int heldLevel(SkyBlockPlayer player, EnchantmentType type) {
        return levelOn(new SkyBlockItem(player.getItemInMainHand()), type);
    }

    /** The levels of the enchantment on the worn armor, one entry per piece that has it. */
    public static IntStream wornLevels(SkyBlockPlayer player, EnchantmentType type) {
        return Arrays.stream(player.getArmor()).mapToInt(piece -> levelOn(piece, type)).filter(level -> level > 0);
    }

    /** Removes what cannot stay on the item next to {@code added}. */
    public static void removeDisplaced(ItemAttributeHandler item, EnchantmentType added) {
        for (SkyBlockEnchantment present : item.getEnchantments().toList()) {
            boolean displaced = added == EnchantmentType.ONE_FOR_ALL
                    || present.type() == EnchantmentType.ONE_FOR_ALL
                    || added.isUltimate() && present.type().isUltimate();
            if (displaced) item.removeEnchantment(present.type());
        }
    }

    public static boolean isUltimateBook(SkyBlockItem item) {
        List<SkyBlockEnchantment> enchantments = item.getAttributeHandler().getEnchantments().toList();
        return isBook(item) && enchantments.size() == 1 && enchantments.getFirst().type().isUltimate();
    }

    public static boolean canCombine(SkyBlockPlayer player, SkyBlockItem target, SkyBlockItem book) {
        SkyBlockEnchantment result = combine(target, book);
        if (result == null) return false;
        if (isBook(target)) return true;
        UltimateEnchantment enchantment = (UltimateEnchantment) result.type().getEnch();
        return enchantment.canApplyTo(target)
                && player.getSkills().getCurrentLevel(SkillCategories.ENCHANTING) >= enchantment.getRequiredEnchantingLevel();
    }

    /** What the ultimate book turns the target's ultimate into, or null if the two do not go together. */
    public static @Nullable SkyBlockEnchantment combine(SkyBlockItem target, SkyBlockItem book) {
        SkyBlockEnchantment added = on(book);
        SkyBlockEnchantment present = on(target);
        if (added == null) return null;
        if (present == null || present.type() != added.type()) return isBook(target) ? null : added;
        if (present.level() > added.level()) return null;
        if (present.level() < added.level()) return added;
        int maximum = ((UltimateEnchantment) added.type().getEnch()).getHighestLevel();
        return added.level() >= maximum ? null : new SkyBlockEnchantment(added.type(), added.level() + 1);
    }

    private static boolean isBook(SkyBlockItem item) {
        return item.getAttributeHandler().getPotentialType() == ItemType.ENCHANTED_BOOK;
    }
}
