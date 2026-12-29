package net.swofty.type.skyblockgeneric.event.actions.player;

import net.minestom.server.event.player.PlayerSpawnEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerCollectAllowance implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerSpawnEvent event) {
        if (!event.isFirstSpawn()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        int coins = CommunityUpgrades.collectAllowance(player, System.currentTimeMillis());
        if (coins > 0) player.sendMessage("<a>You received <6>{:,} coins <a>from your daily Coins Allowance!", coins);
        CommunityUpgrades.awardExperience(player);
        if (player.getSkyBlockIsland() != null) player.getSkyBlockIsland().updateSize(player);
    }
}
