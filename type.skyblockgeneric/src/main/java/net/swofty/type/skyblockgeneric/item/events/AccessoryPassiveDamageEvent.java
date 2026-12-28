package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;

import java.util.Set;

public final class AccessoryPassiveDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamagedByMobValueUpdateEvent event = (PlayerDamagedByMobValueUpdateEvent) valueEvent;
        Set<ItemType> active = event.getPlayer().getStatistics().getActiveAccessories();
        double damage = ((Number) event.getValue()).doubleValue()
                * AccessoryPassives.incomingMultiplier(active, event.getMob().getMobTypes());
        damage *= AccessoryPassives.burststopperMultiplier(active, damage, event.getPlayer().getMaxHealth());
        event.setValue((float) damage);
    }
}
