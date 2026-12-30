package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class WitherImpactAbility extends RegisteredAbility {
    public static final String SHIELD_BUFF = "WITHER_SHIELD";
    private static final int TELEPORT_DISTANCE = 10;

    public WitherImpactAbility() {
        super("WITHER_IMPACT", "Wither Impact",
                (_, _) -> "<7>Teleport <a>10 blocks <7>ahead of you. Then implode dealing <c>10,000 <7>damage to nearby enemies. Also applies the <e>Wither Shield <7>scroll ability reducing damage taken and granting an absorption shield for <e>5 <7>seconds.",
                AbilityActivation.RIGHT_CLICK, 3, new AbilityMovementManaCost(ImplosionAbility.MANA_COST),
                (player, _, _, _) -> {
                    InstantTransmissionAbility.teleport(player, TELEPORT_DISTANCE);
                    ImplosionAbility.explode(player, player.getPosition(), "Implosion");
                    applyShield(player);
                    return true;
                });
    }

    private static void applyShield(SkyBlockPlayer player) {
        if (WitherShieldAbility.isShielded(player) || player.getVitality() < WitherShieldAbility.VITALITY_COST) return;
        player.spendVitality(WitherShieldAbility.VITALITY_COST);
        WitherShieldAbility.shield(player);
    }
}
