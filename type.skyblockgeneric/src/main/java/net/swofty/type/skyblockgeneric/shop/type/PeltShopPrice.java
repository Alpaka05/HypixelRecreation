package net.swofty.type.skyblockgeneric.shop.type;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.trapper.Pelts;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PeltShopPrice implements ShopPrice {
    int amount;

    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<5>{} Pelt{}", StringUtility.commaify(amount), amount != 1 ? "s" : ""));
    }

    @Override
    public String getNamePlural() {
        return "Pelts";
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return Pelts.get(player) >= amount;
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
        Pelts.add(player, -amount);
    }

    @Override
    public ShopPrice multiply(int amount) {
        return new PeltShopPrice(this.amount * amount);
    }

    @Override
    public ShopPrice divide(double amount) {
        return new PeltShopPrice(Math.max((int) (this.amount / amount), 1));
    }
}
