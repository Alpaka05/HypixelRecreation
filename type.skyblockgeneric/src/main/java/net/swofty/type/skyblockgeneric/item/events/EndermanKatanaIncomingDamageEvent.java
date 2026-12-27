package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;

public final class EndermanKatanaIncomingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamagedByMobValueUpdateEvent event = (PlayerDamagedByMobValueUpdateEvent) valueEvent;
        EndermanKatana katana = EndermanKatana.against(event.getPlayer(), event.getMob());
        if (katana == null) return;
        float damage = ((Number) event.getValue()).floatValue();
        event.setValue(damage * (100 - katana.getDamageReductionPercent()) / 100F);
    }
}
