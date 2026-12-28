package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentTransylvanian;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.RegenerationValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Health regenerates once a second, which is when Transylvanian heals as well. */
public final class TransylvanianRegenerationEvent extends SkyBlockValueEvent {
    @Override
    public Class<? extends ValueUpdateEvent> getValueEvent() {
        return RegenerationValueUpdateEvent.class;
    }

    @Override
    public void run(ValueUpdateEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        List<Integer> levels = player.getEnchantmentHandler().getArmorLevels(EnchantmentType.TRANSYLVANIAN);
        if (levels.isEmpty() || player.getInstance() == null) return;
        int enemies = AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), EnchantmentTransylvanian.RANGE).size();
        event.setValue(((Number) event.getValue()).floatValue()
                + EnchantmentTransylvanian.healthPerSecond(levels.getFirst(), enemies));
    }
}
