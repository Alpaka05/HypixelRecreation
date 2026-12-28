package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;

public class DojoBeltIncomingDamageEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return PlayerDamagedByMobValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        DatapointInventory inventory = event.getPlayer().getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class);
        SkyBlockItem equipped = new SkyBlockItem(inventory.getValue().getBelt());
        DojoBelt belt = DojoBelt.of(equipped.getAttributeHandler().getPotentialType());
        if (belt == null) return;

        float damage = ((Number) event.getValue()).floatValue();
        event.setValue((float) (damage * (100 - belt.getDamageReductionPercent()) / 100));
    }
}
