package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.gui.inventories.abiphone.AbiphoneView;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreConfig;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AbiphoneComponent extends SkyBlockItemComponent {
	public static final int MAX_TRIOS = 25;
	private static final int CONTACTS_PER_TRIO = 3;

	private final int maxContacts;

	public AbiphoneComponent(int maxContacts, int maxDiscs, List<AbiphoneFeature> features) {
		this.maxContacts = maxContacts;
		addInheritedComponent(new LoreUpdateComponent(new LoreConfig((_, player) -> lore(player, maxDiscs, features), null), false));
		addInheritedComponent(new InteractableComponent(
				(player, item) -> player.openView(new AbiphoneView(), new AbiphoneView.State(item)),
				null,
				null
		));
		addInheritedComponent(new TrackedUniqueComponent());
	}

	/** Contact slots from Abiphone Contacts Trios count for every Abiphone. */
	public int getMaxContacts(@Nullable SkyBlockPlayer player) {
		return maxContacts + (player == null ? 0 : CONTACTS_PER_TRIO * player.getAbiphoneContactTrios().getValue());
	}

	public static void useTrio(SkyBlockPlayer player) {
		DatapointInteger trios = player.getAbiphoneContactTrios();
		if (trios.getValue() >= MAX_TRIOS) {
			player.sendMessage("<c>You've reached the addons limit of {}!", MAX_TRIOS);
			return;
		}
		if (player.takeItem(ItemType.ABIPHONE_CONTACTS_TRIO, 1) == null) return;
		trios.setValue(trios.getValue() + 1);
		player.sendMessage("<a>You've <o>elevated</o> your Abiphone contacts limit by +{}!", CONTACTS_PER_TRIO);
	}

	private List<String> lore(@Nullable SkyBlockPlayer player, int maxDiscs, List<AbiphoneFeature> features) {
		List<String> lore = new ArrayList<>(List.of(
				"<7>A device that can be used to contact",
				"<7>people! Click NPCs to add them to ",
				"<7>your contacts!",
				" ",
				"<7>Features:",
				" <7>Maximum Contacts: <b>" + getMaxContacts(player)
		));

		if (maxDiscs > 0) {
			lore.add(" <7>Maximum Music Discs: <b>" + maxDiscs);
		}

		if (!features.isEmpty()) {
			for (AbiphoneFeature feature : features) {
				lore.add(" " + feature.colorCode + "<l>" + StringUtility.toNormalCase(feature.name()));
			}
		}

		lore.add(" ");
		lore.add("<e>Right-click to open!");

		return lore;
	}

	public enum AbiphoneFeature {
		CONTACTS_DIRECTORY("<a>"),
		DO_NOT_DISTURB_MODE("<c>"),
		RINGTONES("<6>"),
		TIC_TAC_TOE("<5>"),
		SNAKE("<5>"),
		SPEED_DIAL("<b>");

		public final String colorCode;

		AbiphoneFeature(String colorCode) {
			this.colorCode = colorCode;
		}
	}

}
