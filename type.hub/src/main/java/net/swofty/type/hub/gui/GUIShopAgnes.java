package net.swofty.type.hub.gui;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalShopView;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;

public class GUIShopAgnes extends SeasonalShopView {

    public GUIShopAgnes() {
        super("Agnes");
    }

    @Override
    public void initializeShopItems() {
        attach(ItemType.WITCH_TALISMAN, new ItemShopPrice(ItemType.FESTERING_FLY, 32));
        attachUpgrade(ItemType.WITCH_RING, ItemType.WITCH_TALISMAN,
                new ItemShopPrice(ItemType.VOID_OOZE, 64), new ItemShopPrice(ItemType.FROG_LEGS, 64));
        attachUpgrade(ItemType.WITCH_ARTIFACT, ItemType.WITCH_RING,
                new ItemShopPrice(ItemType.SMOLDERING_EMBERS, 64), new ItemShopPrice(ItemType.SPELL_SOOT, 64),
                new ItemShopPrice(ItemType.GELATINOUS_GLOOP, 64));
        attach(ItemType.PIG_BRAIN_MIXIN, new ItemShopPrice(ItemType.FROG_LEGS, 128));
        attachPet(ItemType.WITCH_PET, Rarity.COMMON, new ItemShopPrice(ItemType.FESTERING_FLY, 64));
    }
}
