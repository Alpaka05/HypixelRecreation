package net.swofty.type.skyblockgeneric.event.actions.custom.skill;

import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetExperience;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.SkillUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionSkillPetLevel implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(SkillUpdateEvent event) {
        if (event.getNewValueRaw() <= event.getOldValueRaw()) return;
        double xp = event.getNewValueRaw() - event.getOldValueRaw();
        if (xp <= 0) return;

        SkyBlockPlayer player = event.getPlayer();
        SkyBlockItem enabledPet = player.getPetData().getEnabledPet();

        if (enabledPet == null) return;
        PetComponent pet = enabledPet.getComponent(PetComponent.class);
        SkillCategories skill = event.getSkillCategory();
        double baseExperience = PetExperience.base(pet.getSkillCategory(), skill, xp);
        if (baseExperience <= 0) return;

        player.getSkills().increase(player, SkillCategories.TAMING, baseExperience);

        ItemAttributePetData.PetData petData = enabledPet.getAttributeHandler().getPetData();
        if (petData.isMaxLevel(enabledPet.getAttributeHandler().getRarity())) return;

        PetItemComponent heldItem = PetItemComponent.getHeldBy(enabledPet);
        double petExperience = PetExperience.withGrowth(baseExperience,
                player.getSkills().getCurrentLevel(SkillCategories.TAMING),
                heldItem == null ? 0 : heldItem.getPetGrowth(skill));
        petExperience = player.getPetData()
                .dispatch(new PetEvent.PetExperience(player, null, petExperience)).amount()
                * AccessoryEffects.petExperienceMultiplier(player);
        boolean hasLeveled = petData.addExperience(petExperience, enabledPet.getAttributeHandler().getRarity());

        if (hasLeveled) {
            player.sendMessage(
                    "<a>Your {} <a>leveled up to level <9>{}<a>!",
                    Text.of("<color:{}>{}",
                            enabledPet.getAttributeHandler().getRarity().getColor(),
                            pet.getPetName()),
                    petData.getAsLevel(enabledPet.getAttributeHandler().getRarity())
            );
            PetEntityImpl entity = player.getPetData().getEnabledPetEntityImpl();
            if (entity != null) entity.refreshName();
        }
    }
}
