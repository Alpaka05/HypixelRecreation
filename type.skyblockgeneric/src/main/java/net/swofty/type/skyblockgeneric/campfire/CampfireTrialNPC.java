package net.swofty.type.skyblockgeneric.campfire;

import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.NPCConfiguration;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.Map;

/** A member of a campfire cult who upgrades the badge of its trial. */
public abstract class CampfireTrialNPC extends HypixelNPC {
	protected final CampfireTrial trial;

	protected CampfireTrialNPC(CampfireTrial trial, NPCConfiguration configuration) {
		super(configuration);
		this.trial = trial;
	}

	protected void upgradeBadge(SkyBlockPlayer player) {
		int completedTrials = trial.completedTrials(player);
		ItemType earned = trial.badgeFor(completedTrials);
		SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
		ItemType badge = held.getAttributeHandler().getPotentialType();

		if (badge == null || !badge.name().startsWith(trial.getBadgePrefix())) {
			ItemType carried = player.getTalismans().stream()
					.filter(type -> type.name().startsWith(trial.getBadgePrefix()))
					.max(Comparator.comparingInt(this::badgeNumber)).orElse(null);
			if (carried != null && badgeNumber(carried) < badgeNumber(earned)) {
				sendNPCMessage(player, "<c>I need you to hold your <7>{} <c>so I can upgrade it!", carried.getDisplayName());
				return;
			}
			sendNextTrial(player, completedTrials);
			return;
		}
		if (badgeNumber(badge) >= badgeNumber(earned)) {
			sendNextTrial(player, completedTrials);
			return;
		}

		ItemType upgraded = earned;
		if (badge.rarity != earned.rarity) {
			upgraded = ItemType.valueOf(trial.getBadgePrefix() + firstBadgeOf(badge.rarity.upgrade()));
			Map.Entry<ItemType, Integer> logs = trial.getRarityUpgrades().get(upgraded.rarity);
			if (!player.removeItemFromPlayer(logs.getKey(), logs.getValue())) {
				sendNPCMessage(player, "<a>Congrats on completing tier " + trial.getColor() + "{}<a>!",
						StringUtility.getAsRomanNumeral(badgeNumber(upgraded) + 1));
				sendNPCMessage(player, "You are ready for the next badge rarity!");
				sendNPCMessage(player, "To receive it, we require <a>{} <8>x{:,}<f>!",
						logs.getKey().getDisplayName(), logs.getValue());
				return;
			}
		}

		player.setItemInMainHand(ItemStack.AIR);
		player.addAndUpdateItem(upgraded);
		sendNPCMessage(player, "<a>Congrats! <f>Your <7>{} <f>was upgraded to a <7>{}<f>!",
				badge.getDisplayName(), upgraded.getDisplayName());
		if (completedTrials < trial.trials()) {
			sendNPCMessage(player, "Try the " + trial.getColor() + trial.getName() + " {} <f>for a greater challenge!",
					StringUtility.getAsRomanNumeral(completedTrials + 1));
		}
	}

	private void sendNextTrial(SkyBlockPlayer player, int completedTrials) {
		if (completedTrials >= trial.trials()) {
			sendNPCMessage(player, "<a>You've completed each " + trial.getColor() + trial.getName() + "<f>! <a>Congratulations!");
			return;
		}
		sendNPCMessage(player, "Next step is the " + trial.getColor() + trial.getName() + " {}<f>! <7>({:,} damage)",
				StringUtility.getAsRomanNumeral(completedTrials + 1), trial.damagePerSecond(completedTrials + 1));
		sendNPCMessage(player, "Step into the campfire to start the trial and survive for " + trial.getColor() + "10s<f>!");
	}

	private int badgeNumber(ItemType badge) {
		return Integer.parseInt(badge.name().substring(trial.getBadgePrefix().length()));
	}

	private static int firstBadgeOf(Rarity rarity) {
		return switch (rarity) {
			case UNCOMMON -> 4;
			case RARE -> 8;
			case EPIC -> 13;
			case LEGENDARY -> 21;
			default -> 1;
		};
	}
}
