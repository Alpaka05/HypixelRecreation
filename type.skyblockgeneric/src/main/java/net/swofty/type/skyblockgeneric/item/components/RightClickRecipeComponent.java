package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.recipe.GUIRecipe;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import java.util.List;

public class RightClickRecipeComponent extends SkyBlockItemComponent {
    @Getter
    private final List<ItemType> recipeItems;

    public RightClickRecipeComponent(List<String> recipeItems) {
        this.recipeItems = recipeItems.stream().map(ItemType::valueOf).toList();
        addInheritedComponent(new InteractableComponent(
                (player, item) -> player.openView(new GUIRecipe(this.recipeItems)),
                null,
                null
        ));
    }
}