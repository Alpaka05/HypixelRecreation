package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.CrimsonWeapons;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;

public final class CrimsonIncomingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        float damage = ((Number) event.getValue()).floatValue();
        damage = CrimsonEquipment.modifyIncomingDamage(event.getPlayer(), damage);
        event.setValue(CrimsonWeapons.modifyIncomingDamage(event.getPlayer(), damage));
    }
}
