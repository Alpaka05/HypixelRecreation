package net.swofty.type.skyblockgeneric.gui.inventories;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetFoodComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class GUIConfirmPetCandy extends StatelessView {
    private final SkyBlockItem candy;
    private final SkyBlockItem pet;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Confirm", InventoryType.CHEST_3_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        PetFoodComponent food = candy.getComponent(PetFoodComponent.class);
        layout.slot(11, ItemStacks.item(Material.GREEN_TERRACOTTA, """
                <a>Confirm
                <7>Feed {} <7>to your pet.

                <7>Pet Candy Used: <a>{}<7>/<a>{}""", candy.getDisplayNameText(),
                pet.getAttributeHandler().getPetData().getCandyUsed(), PetFoodComponent.MAX_CANDY), (_, viewCtx) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) viewCtx.player();
            player.closeInventory();
            if (player.getPetData().getEnabledPet() == pet) food.feed(player, candy, pet);
        });
        layout.slot(15, ItemStacks.item(Material.RED_TERRACOTTA, "<c>Cancel"),
                (_, viewCtx) -> viewCtx.player().closeInventory());
    }
}
