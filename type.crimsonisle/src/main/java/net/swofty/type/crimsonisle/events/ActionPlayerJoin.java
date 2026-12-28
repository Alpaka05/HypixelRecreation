package net.swofty.type.crimsonisle.events;

import lombok.SneakyThrows;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.swofty.type.crimsonisle.kuudra.KuudraArena;
import net.swofty.type.crimsonisle.kuudra.KuudraPlayer;
import net.swofty.type.crimsonisle.kuudra.KuudraRun;
import net.swofty.type.crimsonisle.kuudra.KuudraRuns;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerJoin implements HypixelEventClass {

    @SneakyThrows
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.CONNECT)
    public void run(AsyncPlayerConfigurationEvent event) {

        final SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();

        KuudraRun run = KuudraRuns.takeInvitation(player.getUuid());
        if (run != null) {
            ((KuudraPlayer) player).setRun(run);
            event.setSpawningInstance(run.instance());
            player.setRespawnPoint(KuudraArena.ENTRY);
            return;
        }
        event.setSpawningInstance(HypixelConst.getInstanceContainer());
        player.setRespawnPoint(HypixelConst.getTypeLoader()
                .getLoaderValues()
                .spawnPosition()
                .apply(player.getOriginServer())
        );
    }

}
