package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Accessories that run on Soulflow: some burn it during combat, others turn it into Overflow Mana afterwards. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SoulflowAccessories {
    private static final long COMBAT_MS = 5_000;
    private static final long UPKEEP_MS = 5_000;
    private static final Map<UUID, Combat> COMBATS = new ConcurrentHashMap<>();

    public static void onCombat(SkyBlockPlayer player) {
        long now = System.currentTimeMillis();
        COMBATS.merge(player.getUuid(), new Combat(now, now + UPKEEP_MS),
                (running, started) -> new Combat(now, running.nextUpkeep()));
    }

    public static void clearCache(UUID player) {
        COMBATS.remove(player);
    }

    /** Runs once per second for every player. */
    public static void tick(SkyBlockPlayer player) {
        Combat combat = COMBATS.get(player.getUuid());
        if (combat == null) return;
        long now = System.currentTimeMillis();
        if (now - combat.lastHit() >= COMBAT_MS) {
            COMBATS.remove(player.getUuid());
            convert(player);
            return;
        }
        if (now < combat.nextUpkeep()) return;
        COMBATS.computeIfPresent(player.getUuid(), (_, running) -> new Combat(running.lastHit(), now + UPKEEP_MS));
        spend(player, (isRunning(player, ItemType.POCKET_ESPRESSO_MACHINE) ? 1 : 0)
                + (isRunning(player, ItemType.HANDY_BLOOD_CHALICE) ? 1 : 0));
    }

    /** Whether an accessory with a Soulflow upkeep is switched on and can pay for it. */
    public static boolean isRunning(SkyBlockPlayer player, ItemType accessory) {
        return soulflow(player) > 0 && isEnabled(player, accessory);
    }

    static void convert(SkyBlockPlayer player) {
        for (Converter converter : Converter.values()) {
            if (!isEnabled(player, converter.accessory)) continue;
            double missing = Math.max(0, converter.overflow - player.getOverflowMana());
            double manaPerSoulflow = (double) converter.overflow / converter.soulflow
                    * (ActiveEffectService.hasMixin(player, Mixin.END_PORTAL_FUMES) ? Mixin.FUMES_OVERFLOW_MULTIPLIER : 1);
            int spent = Math.min(soulflow(player), (int) Math.ceil(missing / manaPerSoulflow));
            spend(player, spent);
            player.addOverflowMana((float) Math.min(missing, spent * manaPerSoulflow));
            return;
        }
    }

    private static boolean isEnabled(SkyBlockPlayer player, ItemType accessory) {
        return player.getStatistics().getActiveAccessoryItems().stream()
                .filter(item -> item.getAttributeHandler().getPotentialType() == accessory)
                .anyMatch(AccessoryToggle::isEnabled);
    }

    static boolean convertsSoulflow(ItemType accessory) {
        return Arrays.stream(Converter.values()).anyMatch(converter -> converter.accessory == accessory);
    }

    static int soulflow(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    private static void spend(SkyBlockPlayer player, int amount) {
        if (amount > 0) datapoint(player).setValue(Math.max(0, soulflow(player) - amount));
    }

    private static DatapointInteger datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class);
    }

    @RequiredArgsConstructor
    private enum Converter {
        SUPERCELL(ItemType.SOULFLOW_SUPERCELL, 4, 600),
        BATTERY(ItemType.SOULFLOW_BATTERY, 4, 400),
        PILE(ItemType.SOULFLOW_PILE, 5, 200);

        private final ItemType accessory;
        private final int soulflow;
        private final int overflow;
    }

    private record Combat(long lastHit, long nextUpkeep) {
    }
}
