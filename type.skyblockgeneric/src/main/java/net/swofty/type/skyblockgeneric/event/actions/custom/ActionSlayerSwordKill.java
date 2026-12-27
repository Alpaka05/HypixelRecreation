package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.gear.SlayerSword;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Pays out the Combat Wisdom that slayer swords grant only against their own prey. */
public class ActionSlayerSwordKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        SlayerSword sword = SlayerSword.of(new SkyBlockItem(player.getItemInMainHand()));
        if (sword == null) return;
        double bonus = event.getKilledMob().getOtherLoot().getSkillXPAmount()
                * sword.combatWisdomAgainst(event.getKilledMob()) / 100D;
        if (bonus <= 0) return;
        DatapointSkills.PlayerSkills skills = player.getSkills();
        skills.setRaw(player, SkillCategories.COMBAT, skills.getRaw(SkillCategories.COMBAT) + bonus);
    }
}
