package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;

public class SeaCreatureDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamageMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamageMobValueUpdateEvent event = (PlayerDamageMobValueUpdateEvent) valueEvent;
        if (!(event.getMob() instanceof SeaCreatureMob seaCreature)) return;

        boolean withFishingRod = event.getPlayer().getItemInMainHand().material() == Material.FISHING_ROD;
        double damage = ((Number) event.getValue()).doubleValue();
        event.setValue((float) seaCreature.modifyIncomingDamage(event.getPlayer().getUuid(), withFishingRod, damage));
    }
}
