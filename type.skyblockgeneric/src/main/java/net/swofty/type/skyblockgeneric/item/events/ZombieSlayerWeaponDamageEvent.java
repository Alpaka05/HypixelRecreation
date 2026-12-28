package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.zombie.ZombieSlayerWeapon;

public final class ZombieSlayerWeaponDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamageMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent valueEvent) {
        PlayerDamageMobValueUpdateEvent event = (PlayerDamageMobValueUpdateEvent) valueEvent;
        ZombieSlayerWeapon weapon = ZombieSlayerWeapon.of(new SkyBlockItem(event.getPlayer().getItemInMainHand()));
        if (weapon != null) {
            event.setValue(weapon.modifyDamage(event.getMob(), ((Number) event.getValue()).floatValue()));
        }
    }
}
