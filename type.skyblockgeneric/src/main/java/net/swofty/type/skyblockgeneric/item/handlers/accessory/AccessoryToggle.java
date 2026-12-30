package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** Accessories that can be switched on and off with a right-click. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryToggle {
    private static final String ATTRIBUTE = "accessory_toggle";
    private static final Set<ItemType> OFF_BY_DEFAULT =
            Set.of(ItemType.POCKET_ESPRESSO_MACHINE, ItemType.HANDY_BLOOD_CHALICE, ItemType.GRAVITY_TALISMAN);

    public static boolean isEnabled(SkyBlockItem item) {
        String state = (String) item.getAttribute(ATTRIBUTE).getValue();
        return state.isEmpty() ? !OFF_BY_DEFAULT.contains(item.getAttributeHandler().getPotentialType()) : state.equals("ON");
    }

    public static void toggle(SkyBlockPlayer player, SkyBlockItem item) {
        toggle(player, item, null);
    }

    public static void toggle(SkyBlockPlayer player, SkyBlockItem item, @Nullable Integer bagSlot) {
        boolean enabled = !isEnabled(item);
        item.getAttribute(ATTRIBUTE).setValue(enabled ? "ON" : "OFF");
        AccessoryBagService.saveConfigurable(player, bagSlot, item);
        player.sendMessage(enabled ? "<a>Enabled your {}!" : "<c>Disabled your {}!", item.getDisplayName());
    }

    public static List<String> lore(SkyBlockItem item, @Nullable SkyBlockPlayer viewer) {
        List<String> lore = new ArrayList<>();
        if (viewer != null && SoulflowAccessories.convertsSoulflow(item.getAttributeHandler().getPotentialType())) {
            lore.add("<7>Internalized: <3>" + SoulflowAccessories.soulflow(viewer) + "⸎ Soulflow");
        }
        lore.add("<7>Enabled: " + (isEnabled(item) ? "<a>On" : "<c>Off"));
        lore.add("<e>Right-click to toggle!");
        return lore;
    }
}
