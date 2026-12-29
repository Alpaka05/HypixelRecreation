package net.swofty.type.skyblockgeneric.bestiary;

import net.swofty.type.generic.gui.inventory.item.GUIMaterial;

import java.util.List;
import java.util.stream.Stream;

/** Holds either families or, like Fishing, further categories. */
public record BestiaryCategory(String id, String name, GUIMaterial icon, List<String> lore,
                               List<BestiaryFamily> families, List<BestiaryCategory> subcategories) {
    public List<BestiaryFamily> allFamilies() {
        return Stream.concat(families.stream(), subcategories.stream().flatMap(category -> category.families().stream()))
                .toList();
    }
}
