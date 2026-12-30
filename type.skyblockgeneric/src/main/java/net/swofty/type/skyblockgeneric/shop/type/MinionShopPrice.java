package net.swofty.type.skyblockgeneric.shop.type;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** One minion of an exact tier. */
public record MinionShopPrice(ItemType minion, int tier) implements ShopPrice {

    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<9>{} {:roman} <8>x1", minion.getDisplayName(), tier));
    }

    @Override
    public String getNamePlural() {
        return "minions";
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return findMinion(player).isPresent();
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
        findMinion(player).ifPresent(player::takeItem);
    }

    private Optional<SkyBlockItem> findMinion(SkyBlockPlayer player) {
        return Arrays.stream(player.getAllInventoryItems())
                .filter(item -> item.getAttributeHandler().getPotentialType() == minion)
                .filter(item -> item.getAttributeHandler().getMinionData().tier() == tier)
                .findFirst();
    }

    @Override
    public ShopPrice multiply(int amount) {
        return this;
    }

    @Override
    public ShopPrice divide(double amount) {
        return this;
    }
}
