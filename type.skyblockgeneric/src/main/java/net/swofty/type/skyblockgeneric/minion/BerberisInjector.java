package net.swofty.type.skyblockgeneric.minion;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;

/** Lets a farming minion grow a Lush Berberis every five minutes, however fast it works. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BerberisInjector {
    static final long COOLDOWN_MS = 5 * 60_000;

    static void onHarvest(IslandMinionData.IslandMinion minion, long now) {
        if (now < minion.getNextBerberis() || !isInstalled(minion)) return;
        minion.setNextBerberis(now + COOLDOWN_MS);
        minion.addItem(new SkyBlockItem(ItemType.LUSH_BERBERIS));
    }

    static void produceOffline(IslandMinionData.IslandMinion minion, long duration) {
        int amount = (int) Math.min(Integer.MAX_VALUE, duration / COOLDOWN_MS);
        if (amount > 0 && isInstalled(minion)) minion.addItem(new SkyBlockItem(ItemType.LUSH_BERBERIS, amount));
    }

    private static boolean isInstalled(IslandMinionData.IslandMinion minion) {
        return minion.getExtensionData().hasMinionUpgrade(ItemType.BERBERIS_FUEL_INJECTOR);
    }
}
