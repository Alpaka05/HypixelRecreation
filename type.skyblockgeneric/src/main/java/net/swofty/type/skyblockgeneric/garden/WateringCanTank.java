package net.swofty.type.skyblockgeneric.garden;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;

import java.util.List;
import java.util.Map;

/** How much water a watering can of the Greenhouse carries. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WateringCanTank {
    private static final String ATTRIBUTE = "stored_water";
    private static final Map<ItemType, Integer> CAPACITIES = Map.of(ItemType.HYDRO_CAN_1000, 3_000, ItemType.HYDRO_CAN_TURBO_2000, 5_000,
            ItemType.HYDRO_CAN_ULTRA_3000, 10_000, ItemType.AQUAMASTER_X, 15_000, ItemType.AQUAMASTER_HYDROMAX, 20_000);

    public static int water(SkyBlockItem can) {
        return (Integer) can.getAttribute(ATTRIBUTE).getValue();
    }

    public static void setWater(SkyBlockItem can, int water) {
        can.getAttribute(ATTRIBUTE).setValue(water);
    }

    public static int capacity(SkyBlockItem can) {
        return CAPACITIES.getOrDefault(can.getAttributeHandler().getPotentialType(), 0);
    }

    public static List<String> lore(SkyBlockItem can) {
        return List.of("<7>Water: <b>" + StringUtility.commaify(water(can)) + "<7>/" + capacity(can) / 1_000 + "k");
    }
}
