package net.swofty.type.skyblockgeneric.event.actions.custom.levels;

import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.event.custom.BestiaryUpdateEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.tag.EventTag;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCounter;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRanking;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Most tasks follow from data other systems keep anyway, so it is compared with the completed tasks every few seconds.
 * The first comparison also covers everything that was done before the task was worth SkyBlock XP.
 */
public class ActionTrackLevelProgress implements HypixelEventClass {
    private static final TaskSchedule FIRST_REFRESH = TaskSchedule.seconds(2);
    private static final TaskSchedule REFRESH_INTERVAL = TaskSchedule.seconds(5);

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSpawn(PlayerSpawnEvent event) {
        if (!event.isFirstSpawn()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        player.scheduler().buildTask(() -> {
            player.getSkyBlockExperience().refreshAll();
            SkyBlockLevelRanking.update(player);
        }).delay(FIRST_REFRESH).schedule();
        player.scheduler().buildTask(() -> {
            for (SkyBlockLevelTask task : SkyBlockLevelTask.values()) player.getSkyBlockExperience().refresh(task);
        }).delay(REFRESH_INTERVAL).repeat(REFRESH_INTERVAL).schedule();
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onBreak(CustomBlockBreakEvent event) {
        if (event.getPlayerPlaced()) return;
        MineableBlock block = MineableBlock.get(event.getMaterial().block());
        if (block == null || !block.isOre() && !block.isDwarvenMetal() && !block.isGemstone()) return;

        PlayerSkyBlockExperience experience = event.getPlayer().getSkyBlockExperience();
        experience.increaseCounter(SkyBlockLevelCounter.ORES_MINED);
        if (ElectionManager.isPerkActive(SkyBlockMayor.Perk.MINING_FIESTA)) {
            experience.increaseCounter(SkyBlockLevelCounter.MINING_FIESTA_ORES);
        }
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onKill(BestiaryUpdateEvent event) {
        PlayerSkyBlockExperience experience = event.getPlayer().getSkyBlockExperience();
        BestiaryFamily family = event.getFamily();
        if (family.tier(event.getNewKills()) > family.tier(event.getOldKills())) experience.refresh(SkyBlockLevelTask.BESTIARY_PROGRESS);

        if (event.getNewKills() != event.getOldKills() + 1 || !EventTag.SHARK.activeCheck().getAsBoolean()) return;
        boolean shark = family.mobIds().stream().map(FishingRegistry::getSeaCreature)
                .anyMatch(creature -> creature != null && creature.hasTag("SHARK"));
        if (shark) experience.increaseCounter(SkyBlockLevelCounter.FISHING_FESTIVAL_SHARKS);
    }
}
