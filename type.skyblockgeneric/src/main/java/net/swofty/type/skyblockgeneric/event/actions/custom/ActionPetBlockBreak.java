package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.SkillableMineComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPetBlockBreak implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(CustomBlockBreakEvent event) {
        if (event.getPlayerPlaced()) return;

        SkyBlockPlayer player = event.getPlayer();
        SkyBlockItem block = new SkyBlockItem(event.getMaterial());
        SkillCategories skill = block.hasComponent(SkillableMineComponent.class)
                ? block.getComponent(SkillableMineComponent.class).getCategory()
                : null;

        PetEvent.BlockBroken broken = skill == SkillCategories.FARMING
                ? new PetEvent.CropHarvested(player, null, event.getMaterial(), event.getDrops())
                : new PetEvent.BlockMined(player, null, event.getMaterial(), event.getPoint(), skill, event.getDrops());
        player.getPetData().dispatch(broken);

        for (SkyBlockItem drop : broken.bonusDrops()) {
            player.giveLoot(drop, drop.getAmount(), event.getPoint().asPos());
        }
    }
}
