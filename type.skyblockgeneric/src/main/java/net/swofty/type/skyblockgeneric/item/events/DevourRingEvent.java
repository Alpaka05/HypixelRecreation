package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DevourRingEvent implements HypixelEventClass {
    private static final float HEAL = 10;
    private static final long COOLDOWN_MS = 500;
    private static final Map<UUID, Long> LAST_HEAL = new ConcurrentHashMap<>();

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (!event.getKilledMob().getMobTypes().contains(MobType.UNDEAD)) return;
        if (!player.getStatistics().getActiveAccessories().contains(ItemType.DEVOUR_RING)) return;
        long now = System.currentTimeMillis();
        if (now - LAST_HEAL.getOrDefault(player.getUuid(), 0L) < COOLDOWN_MS) return;
        LAST_HEAL.put(player.getUuid(), now);
        player.heal(HEAL);
    }
}
