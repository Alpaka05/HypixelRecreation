package net.swofty.type.skyblockgeneric.event.actions.custom.bestiary;

import net.swofty.commons.text.Text;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryData;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.event.custom.BestiaryUpdateEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class ActionBestiaryLevelUp implements HypixelEventClass {
	private static final String BORDER = "<3><l>▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬";

	@PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
	public void run(BestiaryUpdateEvent event) {
		SkyBlockPlayer player = event.getPlayer();
		BestiaryFamily family = event.getFamily();

		if (event.getOldKills() == 0 && event.getNewKills() > 0) {
			player.sendMessage("  <3><l>BESTIARY FAMILY UNLOCKED </l><b>{}", family.name());
		}

		int oldTier = family.tier(event.getOldKills());
		int newTier = family.tier(event.getNewKills());
		if (newTier <= oldTier) return;

		player.sendMessage(BORDER);
		levelUpLines(family, oldTier, newTier, player.getBestiaryData().getTotalTiers()).forEach(player::sendMessage);
		player.sendMessage(BORDER);
	}

	static List<Text> levelUpLines(BestiaryFamily family, int oldTier, int newTier, int totalTiers) {
		int tiers = newTier - oldTier;
		String name = family.name();

		List<Text> lines = new ArrayList<>();
		lines.add(Text.empty());
		lines.add(Text.of("<click:run:'/bestiary {}'><center><6><l>BESTIARY</center></click>", name));
		lines.add(oldTier == 0
				? Text.of("<center><b>{} {:roman}</center>", name, newTier)
				: Text.of("<center><b>{} <8>{:roman} ➡ <b>{:roman}</center>", name, oldTier, newTier));
		lines.add(Text.empty());
		lines.add(Text.of("<center><6><l>REWARDS</center>"));
		if (family.pest()) {
			lines.add(Text.of("<center><8>+<a>{:.1} <stat:farming_fortune></center>", BestiaryData.farmingFortune(tiers)));
		} else {
			lines.add(Text.of("<center><8>+<a>{} {} <stat:magic_find></center>", BestiaryData.magicFind(tiers), name));
			lines.add(Text.of("<center><8>+<a>{} {} <stat:strength></center>", BestiaryData.strength(tiers), name));
			lines.add(Text.of("<center><8>+<6>{}% <a>{} <7>coins</center>", BestiaryData.coinPercentage(tiers), name));
			lines.add(Text.of("<center><8>+<a>{}% <7>chance for extra XP orbs</center>", BestiaryData.extraOrbChance(tiers)));
		}
		lines.add(Text.of("<center><8>+<b>{} SkyBlock XP</center>", tiers));
		lines.add(Text.empty());

		int oldMilestone = (totalTiers - tiers) / BestiaryMilestones.TIERS_PER_MILESTONE;
		int milestone = totalTiers / BestiaryMilestones.TIERS_PER_MILESTONE;
		if (milestone > oldMilestone) {
			lines.add(Text.of("<center><6><l>BESTIARY MILESTONE </l><8>{}➡<e>{}</center>", oldMilestone, milestone));
			lines.add(Text.empty());
		}
		return lines;
	}
}
