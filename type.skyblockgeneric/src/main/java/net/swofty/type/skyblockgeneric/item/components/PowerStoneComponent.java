package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.BagPowerText;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PowerStoneComponent extends SkyBlockItemComponent {
    private static final int EXAMPLE_ACCESSORY_POWER = 250;

    public PowerStoneComponent(String itemId) {
        BagPower power = Objects.requireNonNull(BagPower.fromStone(ItemType.get(itemId)),
                "No accessory power is unlocked with " + itemId);
        addInheritedComponent(new ExtraRarityComponent("POWER STONE"));
        addInheritedComponent(new LoreUpdateComponent(new LoreConfig((_, _) -> lore(power), null), false));
    }

    private static List<String> lore(BagPower power) {
        List<String> lore = new ArrayList<>(List.of(
                "<7>Combine <a>x9</a> of this item at the",
                "<6>Thaumaturgist <7>in the <b>Hub <7>to unlock the",
                "<a>" + power.getDisplayName() + " <7>power.",
                "",
                "<7>At <6>" + EXAMPLE_ACCESSORY_POWER + " Accessory Power<7>:"));
        BagPowerText.statistics(power.scaledStatistics(EXAMPLE_ACCESSORY_POWER))
                .forEach(line -> lore.add(line.serialize()));
        if (!power.getUniqueBonus().isEmpty()) {
            lore.add("");
            lore.add("<7>Unique Power Bonus:");
            BagPowerText.statistics(power.uniqueStatistics()).forEach(line -> lore.add(line.serialize()));
        }
        lore.add("");
        lore.add("<4>❣ <c>Requires <a>Combat Skill " + power.getCombatLevel() + "<c>.");
        return lore;
    }
}
