package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.swofty.type.skyblockgeneric.building.BuildersWand;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIBuildersWand;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class BuildersWandAbility extends RegisteredAbility {

    public BuildersWandAbility() {
        super("GRAND_ARCHITECT", "Grand Architect",
                (player, item) -> "<7>Right-Click the face of a block to extend all connected block faces.",
                AbilityActivation.RIGHT_CLICK_BLOCK, 0, new NoAbilityCost(),
                (player, item, origin, face) -> BuildersWand.build(player, origin, face));
    }

    public static RegisteredAbility storage() {
        return new RegisteredAbility("BUILT_IN_STORAGE", "Built-in Storage",
                (_, _) -> "<7>Opens the wand storage. Blocks will be placed from your inventory or the wand storage.",
                AbilityActivation.LEFT_CLICK, 0, new NoAbilityCost(),
                (player, _, _, _) -> {
                    new GUIBuildersWand(player.getHeldSlot()).open(player);
                    return true;
                });
    }
}
