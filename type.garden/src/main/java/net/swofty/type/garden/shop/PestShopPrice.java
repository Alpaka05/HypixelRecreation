package net.swofty.type.garden.shop;

import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Paid with the pests in the vacuum bag. */
public record PestShopPrice(int amount) implements ShopPrice {
    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<2>{} Pest{}", StringUtility.commaify(amount), amount == 1 ? "" : "s"));
    }

    @Override
    public String getNamePlural() {
        return "Pests";
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return GardenGuiSupport.pests(player).getStoredPests() >= amount;
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
        GardenData.GardenPestsData pests = GardenGuiSupport.pests(player);
        pests.setStoredPests(pests.getStoredPests() - amount);
    }

    @Override
    public ShopPrice multiply(int amount) {
        return new PestShopPrice(this.amount * amount);
    }

    @Override
    public ShopPrice divide(double amount) {
        return new PestShopPrice(Math.max(1, (int) (this.amount / amount)));
    }
}
