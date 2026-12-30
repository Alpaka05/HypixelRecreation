package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.event.custom.CollectionUpdateEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerRegionChangeEvent;
import net.swofty.type.skyblockgeneric.event.custom.SkillUpdateEvent;
import net.swofty.type.skyblockgeneric.region.RegionType;

public class ActionAutopet implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onSkillXp(SkillUpdateEvent event) {
        if (event.getNewValueRaw() <= event.getOldValueRaw()) return;
        Autopet.fire(event.getPlayer(), AutopetTrigger.GAIN_SKILL_XP, event.getSkillCategory().name());
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onCollection(CollectionUpdateEvent event) {
        Autopet.fire(event.getPlayer(), AutopetTrigger.GAIN_COLLECTION, event.getItemType().name());
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onMobKill(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockMob mob = event.getKilledMob();
        BestiaryFamily family = mob instanceof BestiaryMob listed ? BestiaryRegistry.family(listed.getMobID()) : null;
        Autopet.fire(event.getPlayer(), AutopetTrigger.KILL_MOB, family == null ? "" : family.id(),
                mob instanceof SeaCreatureMob ? AutopetOptions.SEA_CREATURE : "",
                mob.getMobTypes().contains(MobType.MYTHOLOGICAL) ? AutopetOptions.MYTHOLOGICAL_MOB : "");
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onRegionChange(PlayerRegionChangeEvent event) {
        if (event.getTo() == RegionType.GLACITE_TUNNELS) Autopet.fire(event.getPlayer(), AutopetTrigger.GLACITE_TUNNELS);
    }
}
