package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.FallDamageValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;

public final class AccessoryFallDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return FallDamageValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        event.setValue(AccessoryPassives.modifyFallDamage(event.getPlayer().getStatistics().getActiveAccessories(),
                ((Number) event.getValue()).floatValue()));
    }
}
