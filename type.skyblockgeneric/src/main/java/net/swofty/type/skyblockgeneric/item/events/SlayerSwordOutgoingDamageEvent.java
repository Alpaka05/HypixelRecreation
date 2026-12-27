package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.gear.SlayerSword;

public final class SlayerSwordOutgoingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamageMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamageMobValueUpdateEvent event = (PlayerDamageMobValueUpdateEvent) valueEvent;
        SlayerSword sword = SlayerSword.of(new SkyBlockItem(event.getPlayer().getItemInMainHand()));
        if (sword == null) return;
        double multiplier = sword.outgoingMultiplier(event.getMob(), event.getPlayer().getArmorSet());
        event.setValue((float) (((Number) event.getValue()).floatValue() * multiplier));
    }
}
