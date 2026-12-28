package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.RegenerationValueUpdateEvent;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;

import java.util.Set;

public final class CrimsonRegenerationEvent extends SkyBlockValueEvent {
    private static final double SECONDS_PER_REGENERATION = 1.5;

    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return RegenerationValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        Set<ItemType> worn = CrimsonEquipment.getWorn(event.getPlayer());
        if (worn.contains(ItemType.LAVA_SHELL_NECKLACE)) {
            event.setValue(0F);
            return;
        }
        float regeneration = ((Number) event.getValue()).floatValue();
        event.setValue((float) (regeneration + CrimsonEquipment.healthPerSecond(worn) * SECONDS_PER_REGENERATION));
    }
}
