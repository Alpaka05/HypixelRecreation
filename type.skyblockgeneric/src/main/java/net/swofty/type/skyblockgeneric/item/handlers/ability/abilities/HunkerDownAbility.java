package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;

public class HunkerDownAbility extends RegisteredAbility {
    private static final float ABSORPTION = 100;
    private static final float GOLEM_ARMOR_ABSORPTION = 200;
    private static final int DURATION_TICKS = 20 * 30;

    public HunkerDownAbility() {
        super("HUNKER_DOWN", "Hunker Down",
                (_, _) -> "<7>Grants <6>100❤ <7>for <a>30s<7>. If you are wearing a full set of <9>Golem Armor<7>, grants <6>200❤ <7>instead.",
                AbilityActivation.RIGHT_CLICK, 20 * 60, new AbilityVitalityCost(10),
                (player, _, _, _) -> {
                    float absorption = player.getArmorSet() == ArmorSetRegistry.GOLEM ? GOLEM_ARMOR_ABSORPTION : ABSORPTION;
                    player.setAdditionalHearts(Math.max(absorption, player.getAdditionalHearts()));
                    MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                        if (player.isOnline() && player.getAdditionalHearts() <= absorption) player.setAdditionalHearts(0);
                    }, TaskSchedule.tick(DURATION_TICKS), TaskSchedule.stop());
                    return true;
                });
    }
}
