package net.swofty.type.skyblockgeneric.shop.type;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.seasonal.gift.NorthStars;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NorthStarShopPrice implements ShopPrice {
    int amount;

    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<d>{} North Star{}", StringUtility.commaify(amount), amount != 1 ? "s" : ""));
    }

    @Override
    public String getNamePlural() {
        return "North Stars";
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return NorthStars.get(player) >= amount;
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
        NorthStars.add(player, -amount);
    }

    @Override
    public ShopPrice multiply(int amount) {
        return new NorthStarShopPrice(this.amount * amount);
    }

    @Override
    public ShopPrice divide(double amount) {
        return new NorthStarShopPrice(Math.max((int) (this.amount / amount), 1));
    }
}
