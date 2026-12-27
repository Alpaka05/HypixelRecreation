package net.swofty.type.skyblockgeneric.shop.type;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReputationShopPrice implements ShopPrice {
    CrimsonFaction faction;
    int reputation;

    @Override
    public List<Text> getGUIDisplay() {
        return List.of(Text.of("<c>Requires " + faction.getColor() + "{:,} {} Reputation", reputation, faction.getDisplayName()));
    }

    @Override
    public String getNamePlural() {
        return faction.getDisplayName() + " Reputation";
    }

    @Override
    public boolean canAfford(SkyBlockPlayer player) {
        return CrimsonIsleService.getData(player).getReputation(faction) >= reputation;
    }

    @Override
    public void processPurchase(SkyBlockPlayer player) {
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
