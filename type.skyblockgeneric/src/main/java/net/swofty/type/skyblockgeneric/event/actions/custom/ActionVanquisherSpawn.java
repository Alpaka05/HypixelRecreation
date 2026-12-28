package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobVanquisher;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class ActionVanquisherSpawn implements HypixelEventClass {
    private static final Map<UUID, Integer> KILLS_WITHOUT_VANQUISHER = new ConcurrentHashMap<>();
    private static final int BASE_ODDS = 640;
    private static final int GUARANTEED_KILLS = 750;

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE
                || event.getKilledMob() instanceof MobVanquisher) return;

        SkyBlockPlayer player = event.getPlayer();
        int kills = KILLS_WITHOUT_VANQUISHER.merge(player.getUuid(), 1, Integer::sum);
        if (ThreadLocalRandom.current().nextDouble()
                >= spawnChance(kills) * (1 + (CrimsonEssencePerk.WITHER_PIPER.getValue(player)
                + AttributeEffectService.value(player, "R59")) / 100)) return;

        KILLS_WITHOUT_VANQUISHER.remove(player.getUuid());
        new MobVanquisher().setInstance(player.getInstance(), event.getKilledMob().getPosition());
        player.sendMessage("<c>A <5>Vanquisher <c>is spawning nearby!");
        player.playSound(Sound.sound(Key.key("entity.wither.spawn"), Sound.Source.HOSTILE, 1f, 1f));
    }

    static double spawnChance(int kills) {
        if (kills >= GUARANTEED_KILLS) return 1;
        return (kills > BASE_ODDS ? 2D : 1D) / BASE_ODDS;
    }
}
