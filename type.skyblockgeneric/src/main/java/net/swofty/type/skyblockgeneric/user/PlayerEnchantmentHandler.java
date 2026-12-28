package net.swofty.type.skyblockgeneric.user;

import net.minestom.server.entity.PlayerHand;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public record PlayerEnchantmentHandler(SkyBlockPlayer player) {
    private static final List<PlayerItemOrigin> ARMOR_SLOTS = List.of(PlayerItemOrigin.HELMET,
            PlayerItemOrigin.CHESTPLATE, PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS);

    public @Nullable EnchantmentHandlerResponse getItemWithHighestLevelOf(EnchantmentType type, EnchantedItemSource... sources) {
        SkyBlockItem highest = null;
        int highestLevel = 0;
        EnchantedItemSource usedSource = null;

        for (EnchantedItemSource source : sources) {
            for (SkyBlockItem item : source.items.apply(player)) {
                SkyBlockEnchantment enchantment = item.getAttributeHandler().getEnchantment(type);
                if (enchantment == null || !enchantment.isUsableBy(player)) continue;

                int level = enchantment.level();
                if (level > highestLevel) {
                    highest = item;
                    highestLevel = level;
                    usedSource = source;
                }
            }
        }

        return highest == null ? null : new EnchantmentHandlerResponse(highest, highestLevel, usedSource);
    }

    /** Pays for enchanting an item, which is what the Enchanting skill grows from. */
    public void spendLevels(int levels) {
        if (levels <= 0) return;
        player.setLevel(player.getLevel() - levels);
        player.getSkills().increase(player, SkillCategories.ENCHANTING, 3.5 * Math.pow(levels, 1.5));
    }

    /** The level of the enchantment on every worn armor piece that has it. */
    public List<Integer> getArmorLevels(EnchantmentType type) {
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());
        return ARMOR_SLOTS.stream()
                .map(slot -> cache.get(slot).getAttributeHandler().getEnchantment(type))
                .filter(enchantment -> enchantment != null && enchantment.isUsableBy(player))
                .map(SkyBlockEnchantment::level)
                .toList();
    }

    public int getTotalArmorLevel(EnchantmentType type) {
        return getArmorLevels(type).stream().mapToInt(Integer::intValue).sum();
    }

    public record EnchantmentHandlerResponse(SkyBlockItem item, int level, EnchantedItemSource usedSource) { }

    public enum EnchantedItemSource {
        HAND(player -> {
            return List.of(new SkyBlockItem(player.getItemInHand(PlayerHand.MAIN)));
        }),
        ARMOR(player -> {
            return List.of(
                    new SkyBlockItem(player.getHelmet()),
                    new SkyBlockItem(player.getChestplate()),
                    new SkyBlockItem(player.getLeggings()),
                    new SkyBlockItem(player.getBoots())
            );
        }),
        ACCESSORY(player -> player.getAccessoryBag().getAllAccessories()),
        INVENTORY(player -> Arrays.stream(player.getAllInventoryItems()).toList()),
        ;

        private final Function<SkyBlockPlayer, List<SkyBlockItem>> items;

        EnchantedItemSource(Function<SkyBlockPlayer, List<SkyBlockItem>> items) {
            this.items = items;
        }
    }
}
