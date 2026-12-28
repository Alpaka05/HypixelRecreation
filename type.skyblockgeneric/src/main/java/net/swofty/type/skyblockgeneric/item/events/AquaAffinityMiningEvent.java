package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.MiningValueUpdateEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Aqua Affinity doubles the mining rate under water. */
public final class AquaAffinityMiningEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return MiningValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (player.getEnchantmentHandler().getArmorLevels(EnchantmentType.AQUA_AFFINITY).isEmpty()) return;
        if (!player.getInstance().getBlock(player.getPosition().add(0, player.getEyeHeight(), 0)).compare(Block.WATER)) return;
        event.setValue(((Number) event.getValue()).doubleValue() / 2);
    }
}
