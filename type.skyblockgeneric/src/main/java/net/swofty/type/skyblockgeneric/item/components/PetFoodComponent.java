package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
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
    private static final int GABAGOOL_BOOST_LEVEL = 8;
    private static final double GABAGOOL_BOOST = 1.2;

    private final double experience;
    private final boolean candy;
    /** The only food of Wisps, and nothing for any other pet. */
    private final boolean gabagool;

    public PetFoodComponent(double experience, boolean candy, boolean gabagool) {
        this.experience = experience;
        this.candy = candy;
        this.gabagool = gabagool;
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
        PetExperience.add(player, pet, experience * (gabagool
                && SlayerService.slayerLevel(player, SlayerType.INFERNO_DEMONLORD) >= GABAGOOL_BOOST_LEVEL ? GABAGOOL_BOOST : 1));
        player.playSound(Sound.sound(Key.key("entity.generic.eat"), Sound.Source.PLAYER, 1f, 1f));
        return true;
    }

    private boolean canEat(SkyBlockPlayer player, SkyBlockItem pet) {
        if (gabagool != WispPets.isWisp(pet)) {
            player.sendMessage("<c>This pet can't eat that!");
            return false;
        }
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
