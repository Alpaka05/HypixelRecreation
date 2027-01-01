package net.swofty.type.skyblockgeneric.deployable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class DeployAbility extends RegisteredAbility {
    private static final int ORB_VITALITY = 50;
    private static final int FLARE_VITALITY = 10;

    public DeployAbility(Deployable deployable) {
        super("DEPLOY_" + deployable.name(), "Deploy", (_, _) -> description(deployable),
                AbilityActivation.RIGHT_CLICK, cooldownTicks(deployable), cost(deployable),
                (player, item, _, _) -> {
                    Deployables.deploy(player, deployable, ItemModifier.JALAPENO_BOOK.countOn(item) > 0);
                    return true;
                });
    }

    private static int cooldownTicks(Deployable deployable) {
        if (!deployable.isFlare()) return 0;
        return deployable == Deployable.SOS_FLARE ? 200 : 400;
    }

    private static AbilityCost cost(Deployable deployable) {
        if (deployable.isFlare()) {
            return new DeployCost(deployable == Deployable.SOS_FLARE ? 250 : 300, false, FLARE_VITALITY);
        }
        return new DeployCost(50, true, deployable.isMining() ? 0 : ORB_VITALITY);
    }

    private static String description(Deployable deployable) {
        String place = deployable.isFlare() ? "<7>Shoot the flare up in the sky for " : "<7>Place an orb for ";
        List<String> lines = new ArrayList<>();
        lines.add(place + "<a>" + deployable.getSeconds() / 60 + "m <7>buffing up to <b>" + deployable.getMaxPlayers()
                + " <7>players within <a>" + deployable.getRange() + " <7>blocks.");
        if (deployable == Deployable.GLACITE_LANTERN || deployable == Deployable.WILL_O_WISP) {
            lines.add("<7>Affects all players inside a <b>Glacite Mineshaft<7>, regardless of distance.");
        }
        lines.add("");
        lines.add(deployable.getColor() + (deployable.isFlare() ? "Flare" : "Orb") + " Buff: " + deployable.getDisplayName());
        if (deployable.isFlare()) {
            lines.add("<7>Heal <c>" + deployable.getHealing() + "❤ <7>per second while on the <c>Crimson Isle<7>.");
        } else if (!deployable.isMining()) {
            lines.add("<7>Heal yourself for <c>" + deployable.getHealing() + "❤ <7>per second.");
            lines.add("<7>Heal others for <c>" + deployable.getHealingOthers() + "❤ <7>per second.");
        }
        if (deployable.getManaRegeneration() > 0) {
            lines.add("<7>Grants <b>+" + Math.round(deployable.getManaRegeneration() * 100) + "% <7>base mana regen.");
        }
        for (Map.Entry<ItemStatistic, Double> statistic : deployable.getStatistics().getStatisticsBase().entrySet()) {
            if (statistic.getValue() == 0) continue;
            lines.add("<7>Gain <a>+" + StringUtility.decimalify(statistic.getValue(), 1) + " "
                    + statistic.getKey().getDisplayName() + "<7>.");
        }
        lines.add("");
        lines.add("<8>Only one deployable buff applies.");
        return String.join("\n", lines);
    }

    private static final class DeployCost extends AbilityManaCost {
        private final int mana;
        private final boolean percentOfMaximum;
        private final int vitalityCost;
        private final AbilityVitalityCost vitality;

        private DeployCost(int mana, boolean percentOfMaximum, int vitality) {
            super(mana);
            this.mana = mana;
            this.percentOfMaximum = percentOfMaximum;
            this.vitalityCost = vitality;
            this.vitality = new AbilityVitalityCost(vitality);
        }

        @Override
        protected int baseCost(SkyBlockPlayer player) {
            return percentOfMaximum ? Math.round(player.getMaxMana() * mana / 100) : mana;
        }

        @Override
        public boolean canUse(@NonNull SkyBlockPlayer player) {
            return super.canUse(player) && vitality.canUse(player);
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            super.onUse(player, ability);
            vitality.onUse(player, ability);
        }

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {
            if (vitality.canUse(player)) super.onFail(player);
            else vitality.onFail(player);
        }

        @Override
        public String getLoreDisplay() {
            String manaDisplay = "<8>Mana Cost: <3>" + mana + (percentOfMaximum ? "% of max" : "");
            return vitalityCost == 0 ? manaDisplay : manaDisplay + "\n" + vitality.getLoreDisplay();
        }
    }
}
