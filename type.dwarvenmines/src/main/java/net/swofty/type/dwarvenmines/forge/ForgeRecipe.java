package net.swofty.type.dwarvenmines.forge;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Map;

public record ForgeRecipe(ItemType item, int hotmTier, @Nullable CollectionTier collection, Duration duration,
                          int coins, Map<ItemType, Integer> ingredients) {

    public record CollectionTier(ItemType item, int tier) {
        public boolean isReachedBy(SkyBlockPlayer player) {
            int required = CollectionCategories.getCategory(item).getCollection(item).rewards()[tier - 1].requirement();
            return player.getCollection().get(item) >= required;
        }
    }

    public boolean hasHotmTier(SkyBlockPlayer player) {
        return HotmService.data(player).getTier() >= hotmTier;
    }

    public boolean hasCollection(SkyBlockPlayer player) {
        return collection == null || collection.isReachedBy(player);
    }

    public boolean isUnlockedBy(SkyBlockPlayer player) {
        return hasHotmTier(player) && hasCollection(player);
    }

    public boolean isAffordableFor(SkyBlockPlayer player) {
        return player.getCoins() >= coins && ingredients.entrySet().stream()
                .allMatch(ingredient -> availableAmount(player, ingredient.getKey()) >= ingredient.getValue());
    }

    public static int availableAmount(SkyBlockPlayer player, ItemType item) {
        return player.getAmountInInventory(item) + player.getSackItems().getAmount(item);
    }
}
