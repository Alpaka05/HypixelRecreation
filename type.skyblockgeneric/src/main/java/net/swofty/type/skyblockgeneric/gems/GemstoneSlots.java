package net.swofty.type.skyblockgeneric.gems;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeGemData.GemData;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent.GemstoneSlot;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent.ItemRequirement;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Unlocks, fills and empties the gemstone slots of an item. Slots are addressed by their position in the item's
 * {@link GemstoneComponent}; the changes are made on the given item, which the caller hands back to the player.
 */
public final class GemstoneSlots {

    private GemstoneSlots() {
    }

    public static List<GemstoneSlot> of(SkyBlockItem item) {
        return item.hasComponent(GemstoneComponent.class)
                ? item.getComponent(GemstoneComponent.class).getSlots() : List.of();
    }

    /**
     * Gives every slot an entry in the item's data and opens the ones that cost nothing.
     */
    public static void initialize(SkyBlockItem item) {
        List<GemstoneSlot> slots = of(item);
        if (slots.isEmpty()) return;
        GemData data = item.getAttributeHandler().getGemData();
        for (int index = 0; index < slots.size(); index++) {
            if (isFree(slots.get(index))) {
                data.unlockSlot(index);
            } else if (data.getGem(index) == null) {
                data.putGem(new GemData.GemSlots(index, null, false));
            }
        }
    }

    public static boolean isUnlocked(SkyBlockItem item, int index) {
        return isFree(of(item).get(index)) || item.getAttributeHandler().getGemData().isSlotUnlocked(index);
    }

    public static @Nullable ItemType getGem(SkyBlockItem item, int index) {
        GemData.GemSlots slot = item.getAttributeHandler().getGemData().getGem(index);
        return slot == null ? null : slot.getFilledWith();
    }

    /**
     * Takes the unlock cost from the player and opens the slot.
     *
     * @return false if the slot is already open or the player cannot pay
     */
    public static boolean unlock(SkyBlockPlayer player, SkyBlockItem item, int index) {
        if (isUnlocked(item, index)) return false;
        GemstoneSlot slot = of(item).get(index);
        if (player.getCoins() < slot.unlockPrice()) return false;

        Map<ItemType, Integer> items = slot.itemRequirements().stream()
                .collect(Collectors.toMap(ItemRequirement::itemId, ItemRequirement::amount, Integer::sum));
        if (!player.removeItemsFromPlayer(items)) return false;
        player.removeCoins(slot.unlockPrice());
        item.getAttributeHandler().getGemData().unlockSlot(index);
        return true;
    }

    public static boolean accepts(SkyBlockItem item, int index, @Nullable ItemType gem) {
        Gemstone gemstone = Gemstone.getFromItemType(gem);
        return gemstone != null && isUnlocked(item, index)
                && of(item).get(index).slot().getValidGemstones().contains(gemstone);
    }

    /**
     * @return the first open and empty slot the gemstone fits into, or -1
     */
    public static int findEmptySlot(SkyBlockItem item, @Nullable ItemType gem) {
        for (int index = 0; index < of(item).size(); index++) {
            if (getGem(item, index) == null && accepts(item, index, gem)) return index;
        }
        return -1;
    }

    /**
     * Puts one gemstone into the slot. The caller takes that gemstone from the player. A gemstone that is already in
     * the slot is removed first, which costs the player its removal price.
     *
     * @return false if the gemstone does not fit or the player cannot pay for the removal
     */
    public static boolean apply(SkyBlockPlayer player, SkyBlockItem item, int index, ItemType gem) {
        if (!accepts(item, index, gem)) return false;
        if (getGem(item, index) != null && !remove(player, item, index)) return false;
        GemData data = item.getAttributeHandler().getGemData();
        data.unlockSlot(index);
        data.getGem(index).setFilledWith(gem);
        return true;
    }

    public static int removalCost(ItemType gem) {
        return Gemstone.getFromItemType(gem).getQuality(gem).getCostToRemove();
    }

    /**
     * Takes the removal price from the player and gives them the gemstone back.
     *
     * @return false if the slot is empty or the player cannot pay
     */
    public static boolean remove(SkyBlockPlayer player, SkyBlockItem item, int index) {
        ItemType gem = getGem(item, index);
        if (gem == null || player.getCoins() < removalCost(gem)) return false;
        player.removeCoins(removalCost(gem));
        item.getAttributeHandler().getGemData().removeGem(index);
        player.addAndUpdateItem(gem);
        return true;
    }

    /**
     * The icon is the slot type, its colour the applied gemstone and the brackets the gemstone's quality.
     */
    public static Text getLore(SkyBlockItem item) {
        List<GemstoneSlot> slots = of(item);
        Text lore = Text.of("<7>Gemstones:");
        for (int index = 0; index < slots.size(); index++) {
            ItemType gem = getGem(item, index);
            Gemstone gemstone = Gemstone.getFromItemType(gem);
            TextColor bracket = gemstone == null ? NamedTextColor.DARK_GRAY : gemstone.getQuality(gem).getBracketColor();
            TextColor icon = gemstone != null ? gemstone.getColor()
                    : isUnlocked(item, index) ? NamedTextColor.GRAY : NamedTextColor.DARK_GRAY;
            lore = lore.append(" <color:{0}>[<color:{1}>{2}<color:{0}>]", bracket, icon, slots.get(index).slot().getSymbol());
        }
        return lore;
    }

    private static boolean isFree(GemstoneSlot slot) {
        return slot.unlockPrice() == 0 && slot.itemRequirements().isEmpty();
    }
}
