package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.ExtremeFocusAbility;
import net.swofty.type.skyblockgeneric.user.PlayerAbilityHandler;

public final class AbilityOutgoingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamageMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        PlayerAbilityHandler handler = event.getPlayer().getAbilityHandler();
        double bonus = handler.getBuff(ExtremeFocusAbility.NEXT_HIT_BUFF);
        event.setValue((float) (((Number) event.getValue()).doubleValue() * (1 + bonus)));
    }
}
