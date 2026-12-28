package net.swofty.type.skyblockgeneric.bazaar;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;

import java.util.List;

@Getter
@RequiredArgsConstructor
public enum BazaarCategories {
    FARMING(Material.GOLDEN_HOE, Material.YELLOW_STAINED_GLASS_PANE, "<e>"),
    MINING(Material.DIAMOND_PICKAXE, Material.BLUE_STAINED_GLASS_PANE, "<b>"),
    COMBAT(Material.IRON_SWORD, Material.RED_STAINED_GLASS_PANE, "<c>"),
    WOODS_AND_FISHES(Material.FISHING_ROD, Material.ORANGE_STAINED_GLASS_PANE, "<6>"),
    ODDITIES(Material.ENCHANTING_TABLE, Material.PINK_STAINED_GLASS_PANE, "<d>"),
    ;

    private final Material displayItem;
    private final Material glassItem;
    private final String color;

    public List<BazaarItemSet> getItems() {
        return BazaarRegistry.getSets(this);
    }

    @Override
    public String toString() {
        return StringUtility.toNormalCase(name());
    }
}
