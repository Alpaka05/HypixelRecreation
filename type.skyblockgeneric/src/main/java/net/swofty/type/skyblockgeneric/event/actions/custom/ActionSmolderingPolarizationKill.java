package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.blaze.SmolderingPolarization;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Pays out the Combat Wisdom of Smoldering Polarization, which only counts against Blazes. */
public class ActionSmolderingPolarizationKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (!SmolderingPolarization.isBlaze(event.getKilledMob())
                || ActiveEffectService.level(player, PotionEffectType.SMOLDERING_POLARIZATION) == 0) return;
        double bonus = event.getKilledMob().getOtherLoot().getSkillXPAmount() * SmolderingPolarization.COMBAT_WISDOM / 100D;
        DatapointSkills.PlayerSkills skills = player.getSkills();
        skills.setRaw(player, SkillCategories.COMBAT, skills.getRaw(SkillCategories.COMBAT) + bonus);
    }
}
