package net.swofty.type.skyblockgeneric.item.components;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointPetData;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Turns a summoned Wisp into the next one, which starts at level 1 but keeps its item and the Blazes it killed. */
public class WispUpgradeComponent extends SkyBlockItemComponent {
    private static final int REQUIRED_LEVEL = 80;

    private final ItemType from;
    private final ItemType to;

    public WispUpgradeComponent(ItemType from, ItemType to) {
        this.from = from;
        this.to = to;
        addInheritedComponent(new TrackedUniqueComponent());
    }

    public void apply(SkyBlockPlayer player, PetEntityImpl target) {
        if (target.getPlayer() == player) upgrade(player, target.getPet());
    }

    public boolean upgrade(SkyBlockPlayer player, SkyBlockItem wisp) {
        DatapointPetData.UserPetData pets = player.getPetData();
        if (wisp.getAttributeHandler().getPotentialType() != from) {
            player.sendMessage("<c>This item can only be used on a {}!", from.getDisplayName());
            return false;
        }
        PetData previous = wisp.getAttributeHandler().getPetData();
        if (previous.getAsLevel(wisp.getAttributeHandler().getRarity()) < REQUIRED_LEVEL) {
            player.sendMessage("<c>Your pet must be at least level {} to upgrade it!", REQUIRED_LEVEL);
            return false;
        }
        if (pets.getPet(to) != null) {
            player.sendMessage("<c>You already have a pet of this type.");
            return false;
        }
        SkyBlockItem stone = new SkyBlockItem(player.getItemInMainHand());
        int remaining = stone.getAmount() - 1;
        stone.setAmount(remaining);
        player.setItemInHand(remaining == 0 ? null : stone);

        SkyBlockItem upgraded = new SkyBlockItem(to);
        upgraded.getAttributeHandler().getPetData().setHeldItem(previous.getHeldItem());
        upgraded.getAttributeHandler().getPetData().setBlazeKills(previous.getBlazeKills());
        pets.removePet(from);
        pets.addPet(upgraded);
        pets.setEnabled(to, true);
        pets.updatePetEntityImpl(player);
        player.sendMessage("<a>Your Wisp was upgraded to a {}<a>!", upgraded.getDisplayNameText());
        player.playSound(Sound.sound(Key.key("entity.player.levelup"), Sound.Source.PLAYER, 1f, 1f));
        return true;
    }
}
