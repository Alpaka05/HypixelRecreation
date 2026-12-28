package net.swofty.type.deepcaverns.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Set;
import java.util.stream.Stream;

public class NPCRedstoneMiner extends HypixelNPC {
	private static final Set<String> COMPACTORS = Set.of("PERSONAL_MINING_COMPACTOR_4000", "PERSONAL_COMPACTOR_4000",
			"PERSONAL_COMPACTOR_5000", "PERSONAL_COMPACTOR_6000", "PERSONAL_COMPACTOR_7000");

	public NPCRedstoneMiner() {
		super(new HumanConfiguration() {
			@Override
			public String[] holograms(HypixelPlayer player) {
				return new String[]{"Redstone Miner", "<e><l>CLICK"};
			}

			@Override
			public String signature(HypixelPlayer player) {
				return "wJTZ9MCUjX/mtBuzZcey1VVlywKqV91n8hWUGyrR/37p+gCntLgGzjssYYWqKRWgVosrIPjtye5E23fYMv3lW+SEPdu3o14kjYl+ZPzXLJ/A3Kt8aJO+8TJthGzXGm2fKb3PTmvQVIvAxaoOzDwP9Q8JjXgZcUCoLtY1IGlcAlr4xWqUQNV3UsbNeWG/1W9otKgqrvX9oKBn+ScSQMPItIasG6VKRj/22S/kSlzgkS7ZdewpM6Yzk/sT2srvkKQuM561ZCX1AMq7xhr+OdJRg3zEX3G6PTVDBWk8pWPvTYvCVpkreEfh47WiFRGweWmB4lvTWITDj9dyOHwG1M08bR4w1oVOUkN+RzA7X1/4vSlwOIJIf0s/1JH+hmM1bIvGWl46ZqxitKUyq6/NfSFtWVnlXNshz1+5/eZ8DYGfKUtKiJQvxTU86mZ0kdeUiys97WB8Qs/x/nVoxgz61+LAAp9lQ3EetVgnfyUvJc8aegTnIuJwt18SoPB3w9RTZU40BE7EcXjUE/tcQ7aD/f7MTGhqNokfNmsGatLxOpi8Jg7Z9dKkXpYUIqRP2wm/5ahHfMfQYAamDVTEblpgfJcaEwMUlPlwOjHcwrlTi5a1DjA6s9V9d3SalYEtn+a+YrP51Ib4NhGMXVyE4jOQstMdzaG4JKpJYiNHmwNwU/4QY58=";
			}

			@Override
			public String texture(HypixelPlayer player) {
				return "ewogICJ0aW1lc3RhbXAiIDogMTY5MzkzMDkxNTIyMiwKICAicHJvZmlsZUlkIiA6ICJiMGQ0YjI4YmMxZDc0ODg5YWYwZTg2NjFjZWU5NmFhYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNaW5lU2tpbl9vcmciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTUwM2MwMDg5MDMyNjYwNTA2N2ZmMTZmZmZiYzJkMDUwMjI1MWIzNjgwYzFhY2MxZDY4Y2QzZDA2NGQwNTc3IgogICAgfQogIH0KfQ==";
			}

			@Override
			public Pos position(HypixelPlayer player) {
				return new Pos(25, 104, 16.5, -66, 0);
			}

			@Override
			public boolean looking(HypixelPlayer player) {
				return true;
			}
		});
	}

	@Override
	public void onClick(NPCInteractEvent event) {
		SkyBlockPlayer player = (SkyBlockPlayer) event.player();
		if (isInDialogue(player)) return;

		DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
		if (powers.isRedstoneMinerQuest()) {
			setDialogue(player, "completed");
		} else if (player.getAccessoryBag().getAllAccessories().stream().anyMatch(NPCRedstoneMiner::isCompactor)) {
			setDialogue(player, "compactor-in-bag").thenRun(() -> {
				powers.setRedstoneMinerQuest(true);
				AccessoryBagService.savePowers(player);
			});
		} else if (Stream.of(player.getAllInventoryItems()).anyMatch(NPCRedstoneMiner::isCompactor)) {
			setDialogue(player, "has-compactor");
		} else {
			setDialogue(player, player.hasCustomCollectionAward(CustomCollectionAward.ACCESSORY_BAG)
					? "recipe-unlocked" : "hello");
		}
	}

	private static boolean isCompactor(SkyBlockItem item) {
		ItemType type = item.getAttributeHandler().getPotentialType();
		return type != null && COMPACTORS.contains(type.name());
	}

	@Override
	public DialogueSet[] dialogues(HypixelPlayer player) {
		return Stream.of(
				DialogueSet.builder().key("hello").lines(
						"You'll learn pretty quick mining <6>Redstone <f>that it takes up a lot of space.",
						"Fortunately its own collection provides a solution, I think it's called the Personal Mining Compactor?",
						"It's an Accessory actually, meaning it can go in your <a>Accessory Bag<f>.",
						"We can talk about what that is after you get one. You'll need to reach <6>Redstone Dust II <f>first!"
				).build(),
				DialogueSet.builder().key("recipe-unlocked").lines(
						"Nice job getting to <6>Redstone Dust II <f>and learning the recipe for the Personal Mining Compactor!",
						"You'll need to gather <6>6x Enchanted Redstone Dust <f>in order to craft it.",
						"You can find the specific recipe by going to your <6>Redstone Dust Collection<f>."
				).build(),
				DialogueSet.builder().key("has-compactor").lines(
						"Ah, I see you got your hands on a Personal Mining Compactor!",
						"You can put it in its proper place by opening your <a>SkyBlock Menu<f>, going to <a>Your Bags<f>, and then finally going to the <a>Accessory Bag<f>."
				).build(),
				DialogueSet.builder().key("compactor-in-bag").lines(
						"Nice! As I mentioned before, the Personal Mining Compactor is an Accessory.",
						"You'll find Accessories all across <a>SkyBlock<f>, they'll give you passive abilities, stats, and of course <6>Accessory Power<f>!",
						"I'd recommend talking to Maxwell the <6>Thaumaturgist <f>in the <b>Hub<f>, he'll teach you how to harness your <6>Accessory Power <f>properly.",
						"For now, I've given you <6>+4 Accessory Bag Slots<f>. Y'now, in case you find any more on your journey that you want to store."
				).build(),
				DialogueSet.builder().key("completed").lines(
						"How are you liking your Personal Mining Compactor?",
						"Saves you a lot of time, huh?"
				).build()
		).toArray(DialogueSet[]::new);
	}
}
