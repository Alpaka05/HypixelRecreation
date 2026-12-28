package net.swofty.type.skyblockgeneric.item.set.impl;

import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ArmorSetCooldown {
    private final Map<UUID, Long> readyAt = new ConcurrentHashMap<>();
    private final long durationMs;

    public ArmorSetCooldown(long durationMs) {
        this.durationMs = durationMs;
    }

    public boolean isReady(SkyBlockPlayer player) {
        return System.currentTimeMillis() >= readyAt.getOrDefault(player.getUuid(), 0L);
    }

    /** Starts the cooldown, returns false if it was still running. */
    public synchronized boolean use(SkyBlockPlayer player) {
        if (!isReady(player)) return false;
        readyAt.put(player.getUuid(), System.currentTimeMillis() + durationMs);
        return true;
    }
}
