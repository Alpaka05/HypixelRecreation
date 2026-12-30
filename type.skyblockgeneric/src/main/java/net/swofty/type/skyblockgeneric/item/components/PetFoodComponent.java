package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIConfirmPetCandy;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetExperience;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@Getter
public class PetFoodComponent extends SkyBlockItemComponent {
    public static final int MAX_CANDY = 10;

    private final double experience;
    private final boolean candy;

    public PetFoodComponent(double experience, boolean candy) {
        this.experience = experience;
        this.candy = candy;
    }

    public void offer(SkyBlockPlayer player, SkyBlockItem food, PetEntityImpl target) {
        if (target.getPlayer() != player || !canEat(player, target.getPet())) return;
        if (candy) {
            player.openView(new GUIConfirmPetCandy(food, target.getPet()));
            return;
        }
        feed(player, food, target.getPet());
    }

    /** Uses up one of the food in the player's inventory. */
    public boolean feed(SkyBlockPlayer player, SkyBlockItem food, SkyBlockItem pet) {
        if (!canEat(player, pet)
                || player.takeItem(food.getAttributeHandler().getPotentialType(), 1) == null) return false;

        ItemAttributePetData.PetData petData = pet.getAttributeHandler().getPetData();
        if (candy) {
            petData.setCandyUsed(petData.getCandyUsed() + 1);
            petData.setCandyExperience(petData.getCandyExperience() + experience);
        }
        PetExperience.add(player, pet, experience);
        player.playSound(Sound.sound(Key.key("entity.generic.eat"), Sound.Source.PLAYER, 1f, 1f));
        return true;
    }

    private boolean canEat(SkyBlockPlayer player, SkyBlockItem pet) {
        ItemAttributePetData.PetData petData = pet.getAttributeHandler().getPetData();
        if (petData.isMaxLevel(pet.getAttributeHandler().getRarity())) {
            player.sendMessage("<c>This pet is already at its maximum level!");
            return false;
        }
        if (candy && petData.getCandyUsed() >= MAX_CANDY) {
            player.sendMessage("<c>This pet can't eat any more candy!");
            return false;
        }
        return true;
    }
}
