package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentToxophilite;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Pays the extra Combat XP of Toxophilite and lets the enchantment grow with it. */
public class ActionToxophiliteKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (event.getKilledMob().getSkillCategory() != SkillCategories.COMBAT) return;
        SkyBlockEnchantment enchantment = new SkyBlockItem(player.getItemInMainHand())
                .getAttributeHandler().getEnchantment(EnchantmentType.TOXOPHILITE);
        if (enchantment == null) return;

        double experience = event.getKilledMob().getOtherLoot().getSkillXPAmount();
        DatapointSkills.PlayerSkills skills = player.getSkills();
        skills.setRaw(player, SkillCategories.COMBAT, skills.getRaw(SkillCategories.COMBAT)
                + experience * EnchantmentToxophilite.combatXpBoost(enchantment.level()) / 100);
        player.updateItem(PlayerItemOrigin.MAIN_HAND, item -> grow(item.getAttributeHandler(), experience));
    }

    static void grow(ItemAttributeHandler bow, double experience) {
        double total = bow.getToxophiliteCombatXp() + experience;
        bow.setToxophiliteCombatXp(total);
        int level = EnchantmentToxophilite.levelFor(total);
        if (level <= bow.getEnchantment(EnchantmentType.TOXOPHILITE).level()) return;
        bow.removeEnchantment(EnchantmentType.TOXOPHILITE);
        bow.addEnchantment(new SkyBlockEnchantment(EnchantmentType.TOXOPHILITE, level));
    }
}
