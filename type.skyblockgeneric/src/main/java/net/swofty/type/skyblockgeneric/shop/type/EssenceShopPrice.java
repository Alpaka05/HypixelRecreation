package net.swofty.type.skyblockgeneric.shop.type;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EssenceShopPrice implements ShopPrice {
    Essence essence;
    int amount;

    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<d>{} {}", StringUtility.commaify(amount), essence.getDisplayName()));
    }

    @Override
    public String getNamePlural() {
        return essence.getDisplayName();
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return essence.get(player) >= amount;
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
        essence.add(player, -amount);
    }

    @Override
    public ShopPrice multiply(int amount) {
        return new EssenceShopPrice(essence, this.amount * amount);
    }

    @Override
    public ShopPrice divide(double amount) {
        return new EssenceShopPrice(essence, Math.max((int) (this.amount / amount), 1));
    }
}
