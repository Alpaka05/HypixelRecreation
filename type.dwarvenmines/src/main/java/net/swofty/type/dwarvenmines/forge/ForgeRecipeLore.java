package net.swofty.type.dwarvenmines.forge;

import lombok.experimental.UtilityClass;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
class ForgeRecipeLore {
    static ItemStack.Builder icon(SkyBlockPlayer player, ForgeRecipe recipe) {
        return PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(recipe.item()).getItemStack());
    }

    static List<Text> of(SkyBlockPlayer player, ForgeRecipe recipe) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.empty());
        lore.add(Text.of("<7>Items Required"));
        recipe.ingredients().forEach((item, amount) -> lore.add(Text.of("{} {} <8>x{:,}",
                mark(ForgeRecipe.availableAmount(player, item) >= amount),
                new SkyBlockItem(item).getDisplayNameText(), amount)));
        if (recipe.coins() > 0) {
            lore.add(Text.of("{} <6>{:,} Coins", mark(player.getCoins() >= recipe.coins()), recipe.coins()));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Duration: <b>{}",
                StringUtility.formatTimeLeft(ForgeService.durationMillis(player, recipe))));

        if (!recipe.isUnlockedBy(player)) lore.add(Text.empty());
        if (!recipe.hasHotmTier(player)) {
            lore.add(Text.of("<4>❣ <c>Requires <5>Heart of the Mountain Tier {}<c>.", recipe.hotmTier()));
        }
        if (!recipe.hasCollection(player)) {
            lore.add(Text.of("<4>❣ <c>Requires <a>{} Collection {:roman}<c>.",
                    recipe.collection().item().getDisplayName(), recipe.collection().tier()));
        }
        return lore;
    }

    private static Text mark(boolean met) {
        return Text.of(met ? "<a>✔" : "<c>✖");
    }
}
