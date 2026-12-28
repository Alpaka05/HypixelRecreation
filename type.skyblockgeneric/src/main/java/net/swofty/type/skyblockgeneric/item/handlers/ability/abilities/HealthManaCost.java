package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.swofty.type.skyblockgeneric.item.set.effects.BerserkerBerserkEffect;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.ToDoubleFunction;

final class HealthManaCost extends RegisteredAbility.AbilityManaCost {
    private final int mana;
    private final ToDoubleFunction<SkyBlockPlayer> health;
    private final String healthDisplay;

    HealthManaCost(int mana, ToDoubleFunction<SkyBlockPlayer> health, String healthDisplay) {
        super(mana);
        this.mana = mana;
        this.health = player -> health.applyAsDouble(player) * BerserkerBerserkEffect.healthCostMultiplier(player);
        this.healthDisplay = healthDisplay;
    }

    @Override
    public boolean canUse(SkyBlockPlayer player) {
        return super.canUse(player) && player.getHealth() > health.applyAsDouble(player);
    }

    @Override
    public void onUse(SkyBlockPlayer player, RegisteredAbility ability) {
        if (mana > 0) super.onUse(player, ability);
        player.setHealth((float) (player.getHealth() - health.applyAsDouble(player)));
    }

    @Override
    public void onFail(SkyBlockPlayer player) {
        if (!super.canUse(player)) super.onFail(player);
        else player.sendMessage("<c>You don't have enough health to use this ability!");
    }

    @Override
    public String getLoreDisplay() {
        String healthLine = "<8>Health Cost: <c>" + healthDisplay;
        return mana > 0 ? "<8>Mana Cost: <3>" + StringUtility.commaify(mana) + "\n" + healthLine : healthLine;
    }
}
