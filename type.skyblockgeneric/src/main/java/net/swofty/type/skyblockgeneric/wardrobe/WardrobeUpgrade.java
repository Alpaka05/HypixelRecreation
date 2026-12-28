package net.swofty.type.skyblockgeneric.wardrobe;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/** The slot upgrades of the Community Center. Only one of them can be underway at a time. */
@Getter
@RequiredArgsConstructor
public enum WardrobeUpgrade {
    ARMOR("Armor Wardrobe Slots", new int[]{0, 250, 500, 500, 500, 500, 500, 500, 500},
            DatapointWardrobe.WardrobeData::getCommunitySlots, DatapointWardrobe.WardrobeData::setCommunitySlots),
    EQUIPMENT("Equipment Wardrobe Slots", new int[]{250, 250, 250, 250, 250, 250, 250, 250, 250},
            DatapointWardrobe.WardrobeData::getEquipmentSlots, DatapointWardrobe.WardrobeData::setEquipmentSlots),
    LOADOUT("Loadout Slots", new int[]{500, 500, 500, 500, 500, 500, 500, 500, 500},
            DatapointWardrobe.WardrobeData::getLoadoutSlots, DatapointWardrobe.WardrobeData::setLoadoutSlots);

    public static final long DURATION_MS = 6 * 24 * 60 * 60 * 1000L;

    private final String displayName;
    private final int[] gemCosts;
    private final ToIntFunction<DatapointWardrobe.WardrobeData> slots;
    private final ObjIntConsumer<DatapointWardrobe.WardrobeData> slotSetter;

    public int unlocked(DatapointWardrobe.WardrobeData data) {
        return slots.applyAsInt(data);
    }

    public boolean isMaxed(DatapointWardrobe.WardrobeData data) {
        return unlocked(data) >= gemCosts.length;
    }

    public int nextCost(DatapointWardrobe.WardrobeData data) {
        return gemCosts[unlocked(data)];
    }

    public boolean isUnderway(DatapointWardrobe.WardrobeData data) {
        return name().equals(data.getUpgrade());
    }

    public boolean start(SkyBlockPlayer player, long now) {
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        if (data.getUpgrade() != null || isMaxed(data) || player.getGems() < nextCost(data)) return false;
        player.removeGems(nextCost(data));
        data.setUpgrade(name());
        data.setUpgradeFinishesAt(now + DURATION_MS);
        WardrobeService.save(player);
        return true;
    }

    public boolean claim(SkyBlockPlayer player, long now) {
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        if (!isUnderway(data) || now < data.getUpgradeFinishesAt()) return false;
        slotSetter.accept(data, unlocked(data) + 1);
        data.setUpgrade(null);
        data.setUpgradeFinishesAt(0);
        WardrobeService.save(player);
        return true;
    }
}
