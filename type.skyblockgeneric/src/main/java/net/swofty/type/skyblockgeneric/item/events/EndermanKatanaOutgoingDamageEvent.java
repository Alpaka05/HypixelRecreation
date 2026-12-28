package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;

public final class EndermanKatanaOutgoingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamageMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamageMobValueUpdateEvent event = (PlayerDamageMobValueUpdateEvent) valueEvent;
        EndermanKatana katana = EndermanKatana.against(event.getPlayer(), event.getMob());
        if (katana == null) return;
        float damage = ((Number) event.getValue()).floatValue();
        event.setValue(damage * (100 + katana.getDamageBonusPercent()) / 100F);
    }
}
