package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.zombie.ZombieSlayerWeapon;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Combat Wisdom of the Zombie slayer swords only counts for Undead, so it is added per kill instead of as a stat. */
public final class ZombieSlayerWisdomEvent implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        ZombieSlayerWeapon weapon = ZombieSlayerWeapon.of(new SkyBlockItem(player.getItemInMainHand()));
        if (weapon == null) return;
        double bonus = weapon.bonusCombatXp(event.getKilledMob(), event.getKilledMob().getOtherLoot().getSkillXPAmount());
        if (bonus > 0) {
            player.getSkills().setRaw(player, SkillCategories.COMBAT, player.getSkills().getRaw(SkillCategories.COMBAT) + bonus);
        }
    }
}
