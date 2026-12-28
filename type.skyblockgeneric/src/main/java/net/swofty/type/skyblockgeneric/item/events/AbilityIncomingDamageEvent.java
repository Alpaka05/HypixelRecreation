package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.ExtremeFocusAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.SplashYoFaceAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.WitherImpactAbility;
import net.swofty.type.skyblockgeneric.user.PlayerAbilityHandler;

public final class AbilityIncomingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        PlayerAbilityHandler handler = event.getPlayer().getAbilityHandler();
        double reduction = handler.getBuff(ExtremeFocusAbility.REDUCTION_BUFF) + handler.getBuff(WitherImpactAbility.SHIELD_BUFF);
        double holyIce = handler.getBuff(SplashYoFaceAbility.REDUCTION_BUFF);
        event.setValue((float) (((Number) event.getValue()).doubleValue() * (1 - reduction) * (1 - holyIce)));
    }
}
