package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.entity.Entity;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class InstantHealAbility extends RegisteredAbility {
    private static final int VITALITY_COST = 25;

    public InstantHealAbility(String id, int selfHeal, int othersHeal, int radius) {
        super(id, "Instant Heal",
                (_, _) -> "<7>Heal for <c>" + selfHeal + "❤ <7>and heal players within <a>" + radius
                        + " <7>blocks for <c>" + othersHeal + "❤<7>.",
                AbilityActivation.RIGHT_CLICK, 0, new AbilityVitalityCost(VITALITY_COST),
                (player, _, _, _) -> {
                    player.heal(selfHeal);
                    player.sendMessage("<a>You healed yourself for {} health!", selfHeal);
                    for (Entity entity : player.getInstance().getNearbyEntities(player.getPosition(), radius)) {
                        if (!(entity instanceof SkyBlockPlayer other) || other == player) continue;
                        other.heal(othersHeal);
                        other.sendMessage("<a><l>{}<r><a> healed you for {} health!", player.getUsername(), othersHeal);
                    }
                    return true;
                });
    }
}
