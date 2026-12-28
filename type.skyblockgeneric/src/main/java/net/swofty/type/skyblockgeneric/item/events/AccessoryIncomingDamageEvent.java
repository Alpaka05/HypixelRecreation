package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.SoulflowAccessories;

public class AccessoryIncomingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamagedByMobValueUpdateEvent event = (PlayerDamagedByMobValueUpdateEvent) valueEvent;
        SoulflowAccessories.onCombat(event.getPlayer());
        double damage = ((Number) event.getValue()).doubleValue();
        event.setValue((float) (damage * AccessoryEffects.incomingDamageMultiplier(event.getPlayer(), event.getMob())));
    }
}
