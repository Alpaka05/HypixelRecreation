package net.swofty.type.skyblockgeneric.event.actions.custom.loot;

import net.swofty.type.skyblockgeneric.bestiary.BestiaryData;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentExperience;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

public class VanillaExperienceHandler implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {

        SkyBlockPlayer player = event.getPlayer();
        SkyBlockMob mob = event.getKilledMob();

        if (mob == null) return;

        long xpOrbsDropped;

        // Base XP Orbs (additive)
        long baseXpOrbs = mob.getOtherLoot().getXpOrbAmount();

        // Bestiary Boost (additive)
        if (mob instanceof BestiaryMob bestiaryMob) {
            baseXpOrbs += BestiaryData.rollExtraOrbs(player.getBestiaryData().getTier(bestiaryMob), ThreadLocalRandom.current());
        }

        // Experience enchantment (multiplicative)
        SkyBlockItem mainHandItem = PlayerItemOrigin.getFromCache(player.getUuid()).get(PlayerItemOrigin.MAIN_HAND);
        float experienceEnchBoost = rollExperienceEnchantment(mainHandItem);

        xpOrbsDropped = Math.round(baseXpOrbs * experienceEnchBoost
                * ActiveEffectService.experienceOrbMultiplier(player));

        player.addExperience(xpOrbsDropped);
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onOreMined(CustomBlockBreakEvent event) {
        MineableBlock block = MineableBlock.get(event.getMaterial());
        if (block == null || event.getPlayerPlaced()) return;
        int[] range = block.getExperienceRange();
        if (range[1] == 0) return;

        SkyBlockPlayer player = event.getPlayer();
        SkyBlockItem tool = new SkyBlockItem(player.getItemInMainHand());
        player.addExperience(Math.round(ThreadLocalRandom.current().nextInt(range[0], range[1] + 1)
                * rollExperienceEnchantment(tool)
                * (ReforgeBonuses.has(tool, "Magnetic") ? 2 : 1)
                * ActiveEffectService.experienceOrbMultiplier(player)));
    }

    private static float rollExperienceEnchantment(SkyBlockItem item) {
        SkyBlockEnchantment experience = item.getAttributeHandler().getEnchantment(EnchantmentType.EXPERIENCE);
        return experience != null && EnchantmentExperience.shouldDoubleExperience(experience.level()) ? 2 : 1;
    }
}
