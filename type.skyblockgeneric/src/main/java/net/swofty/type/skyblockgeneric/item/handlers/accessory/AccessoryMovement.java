package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.attribute.AttributeInstance;
import net.minestom.server.entity.attribute.AttributeModifier;
import net.minestom.server.entity.attribute.AttributeOperation;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Autostep and the Gravity Talisman, which change how their owner moves while they are switched on. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryMovement {
    /** On top of the 0.6 blocks every player can step up. */
    private static final AttributeModifier AUTOSTEP = new AttributeModifier(
            Key.key("skyblock", "autostep_talisman"), 0.4, AttributeOperation.ADD_VALUE);
    private static final AttributeModifier GRAVITY = new AttributeModifier(
            Key.key("skyblock", "gravity_talisman"), 1, AttributeOperation.ADD_MULTIPLIED_BASE);

    public static void update(SkyBlockPlayer player) {
        apply(player.getAttribute(Attribute.STEP_HEIGHT), AUTOSTEP,
                !player.isSneaking() && isSwitchedOn(player, ItemType.AUTOSTEP_TALISMAN));
        apply(player.getAttribute(Attribute.GRAVITY), GRAVITY, isSwitchedOn(player, ItemType.GRAVITY_TALISMAN));
    }

    private static void apply(AttributeInstance attribute, AttributeModifier modifier, boolean active) {
        if (attribute.modifiers().contains(modifier) == active) return;
        if (active) attribute.addModifier(modifier);
        else attribute.removeModifier(modifier);
    }

    static boolean isSwitchedOn(SkyBlockPlayer player, ItemType type) {
        return player.getStatistics().getActiveAccessoryItems().stream()
                .anyMatch(item -> item.getAttributeHandler().getPotentialType() == type && AccessoryToggle.isEnabled(item));
    }
}
