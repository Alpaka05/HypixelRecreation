package net.swofty.type.skyblockgeneric.garden;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** The Carrot-Colored Vinyl Set takes any five Pest Vinyls. A full one charms a Garden visitor. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VinylSet {
    private static final String ATTRIBUTE = "vinyls";
    private static final int CAPACITY = 5;
    private static final List<ItemType> VINYLS = List.of(ItemType.VINYL_PRETTY_FLY, ItemType.VINYL_CRICKET_CHOIR,
            ItemType.VINYL_CICADA_SYMPHONY, ItemType.VINYL_RODENT_REVOLUTION, ItemType.VINYL_BUZZIN_BEATS,
            ItemType.VINYL_EARTHWORM_ENSEMBLE, ItemType.VINYL_DYNAMITES, ItemType.VINYL_WINGS_OF_HARMONY,
            ItemType.VINYL_SLOW_AND_GROOVY, ItemType.VINYL_BEETLE, ItemType.VINYL_FIREFLY,
            ItemType.VINYL_IMAGINE_DRAGONFLIES, ItemType.VINYL_PRAY_FOR_ME);

    public static boolean isFull(SkyBlockItem item) {
        return item.getAttributeHandler().getPotentialType() == ItemType.CARROT_COLORED_VINYL_SET && vinyls(item) == CAPACITY;
    }

    public static void fill(SkyBlockPlayer player, SkyBlockItem set) {
        int vinyls = vinyls(set);
        for (ItemType vinyl : VINYLS) {
            while (vinyls < CAPACITY && player.removeItemFromPlayer(vinyl, 1)) vinyls++;
        }
        if (vinyls == vinyls(set)) return;
        set.getAttribute(ATTRIBUTE).setValue(vinyls);
        player.setItemInHand(set);
    }

    public static List<String> lore(SkyBlockItem set) {
        return List.of("<7>Vinyls: <a>" + vinyls(set) + "<7>/<a>" + CAPACITY, "", "<e>Right-click to fill!");
    }

    private static int vinyls(SkyBlockItem set) {
        return (Integer) set.getAttribute(ATTRIBUTE).getValue();
    }
}
