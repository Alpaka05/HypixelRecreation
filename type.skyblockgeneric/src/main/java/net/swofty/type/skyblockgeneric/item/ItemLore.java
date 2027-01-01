package net.swofty.type.skyblockgeneric.item;

import lombok.Getter;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.*;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodLoreBuilder;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.gems.GemstoneSlots;
import net.swofty.type.skyblockgeneric.item.components.*;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreConfig;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.upgrade.DungeonStatistics;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSet;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.Brew;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.text.LoreText;
import net.swofty.type.skyblockgeneric.skilltree.HotfAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreeNodeDefinition;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ItemLore {
	private static final List<ItemStatistic> RENDERED_STATISTICS = List.of(
			ItemStatistic.DAMAGE, ItemStatistic.STRENGTH, ItemStatistic.CRITICAL_CHANCE, ItemStatistic.CRITICAL_DAMAGE,
			ItemStatistic.SEA_CREATURE_CHANCE, ItemStatistic.FISHING_SPEED, ItemStatistic.BONUS_ATTACK_SPEED, ItemStatistic.ABILITY_DAMAGE, ItemStatistic.HEALTH, ItemStatistic.DEFENSE,
			ItemStatistic.SPEED, ItemStatistic.INTELLIGENCE, ItemStatistic.MAGIC_FIND, ItemStatistic.PET_LUCK, ItemStatistic.TRUE_DEFENSE, ItemStatistic.HEALTH_REGENERATION,
			ItemStatistic.MENDING, ItemStatistic.VITALITY, ItemStatistic.FEROCITY, ItemStatistic.MINING_SPEED, ItemStatistic.MINING_FORTUNE,
			ItemStatistic.FARMING_FORTUNE, ItemStatistic.FORAGING_FORTUNE, ItemStatistic.BONUS_PEST_CHANCE, ItemStatistic.COLD_RESISTANCE, ItemStatistic.PRISTINE,
			ItemStatistic.SWING_RANGE, ItemStatistic.RIFT_DAMAGE);

	private static final List<ItemStatistic> RENDERED_ACCESSORY_STATISTICS = Stream.concat(
			RENDERED_STATISTICS.stream(), Arrays.stream(ItemStatistic.values())).distinct().toList();

	@Getter
	private ItemStack stack;

	public ItemLore(ItemStack stack) {
		this.stack = stack;
	}

	@SneakyThrows
	public void updateLore(@Nullable SkyBlockPlayer player) {
		SkyBlockItem item = new SkyBlockItem(stack);
		ItemAttributeHandler handler = item.getAttributeHandler();
		Rarity rarity = handler.getEffectiveRarity();

		Text displayName = displayName(item, stack.material());

		if (item.hasComponent(FishingRodMetadataComponent.class)) {
			FishingRodLoreBuilder.FishingRodLore rodLore = FishingRodLoreBuilder.build(item, player);
			if (rodLore != null) {
				applyFishingRodLore(item, player, displayName, rarity, rodLore);
				return;
			}
		}

		if (item.hasComponent(LoreUpdateComponent.class)) {
			LoreUpdateComponent loreUpdateComponent = item.getComponent(LoreUpdateComponent.class);
			if (loreUpdateComponent.isAbsolute()) {
				applyAbsoluteLore(item, player, loreUpdateComponent.getHandler());
				return;
			}
		}

		LoreText lore = new LoreText(item, player);
		fillUnderName(lore);
		fillBreakingPower(lore);
		fillStatistics(lore, rarity);
		fillGemstones(lore);
		fillPotion(lore);
		fillEnchantments(lore);
		fillRune(lore);
		fillCustomLore(lore);
		fillConfigLore(lore);
		fillAbilities(lore);
		fillStatsBook(lore);
		fillPickaxeAbility(lore);
		fillAxeAbility(lore);
		fillBlazeDagger(lore);
		fillFullSetBonus(lore);
		fillReforgeBonus(lore);
		fillRecipes(lore);
		fillReforgeable(lore);
		fillSoulbound(lore);
		fillRequirements(lore);
		fillStatsWhenShot(lore);
		fillUnfinished(lore);
		fillDyeColor(lore);
		lore.section(LoreText.Sections.RARITY_FOOTER).line("{}", displayRarity(item, rarity));

		this.stack = ItemStacks.lines(stack.builder(), lore.render())
				.amount(item.getAmount())
				.set(DataComponents.CUSTOM_NAME, name(item, displayName, rarity))
				.build();
	}

	private void applyFishingRodLore(SkyBlockItem item, @Nullable SkyBlockPlayer player, Text displayName,
									 Rarity rarity, FishingRodLoreBuilder.FishingRodLore rodLore) {
		LoreText lore = new LoreText(item, player);
		TextBody.Section section = lore.section(LoreText.Sections.ABSOLUTE);
		rodLore.lore().forEach(line -> section.line(Text.parseLenient(line)));

		this.stack = ItemStacks.lines(stack.builder(), lore.render())
				.set(DataComponents.CUSTOM_NAME, name(item, displayName, rarity))
				.build();
	}

	private void applyAbsoluteLore(SkyBlockItem item, @Nullable SkyBlockPlayer player, LoreConfig loreConfig) {
		Text forcedDisplayName;
		if (item.hasComponent(CustomDisplayNameComponent.class)) {
			forcedDisplayName = item.getComponent(CustomDisplayNameComponent.class).getDisplayName(item);
		} else {
			forcedDisplayName = Text.literal(StringUtility.toNormalCase(item.getAttributeHandler().getTypeAsString()));
		}

		if (loreConfig.displayNameGenerator() != null) {
			forcedDisplayName = Text.parseLenient(loreConfig.displayNameGenerator().apply(item, player));
		}

		LoreText lore = new LoreText(item, player);
		if (loreConfig.loreGenerator() != null) {
			TextBody.Section section = lore.section(LoreText.Sections.ABSOLUTE);
			loreConfig.loreGenerator().apply(item, player).forEach(line -> section.line(LoreText.gray(line)));
		}

		this.stack = ItemStacks.name(ItemStacks.lines(stack.builder(), lore.render()),
				forcedDisplayName).build();
	}

	private static void fillUnderName(LoreText lore) {
		SkyBlockItem item = lore.item();
		TextBody.Section section = lore.section(LoreText.Sections.UNDER_NAME);

		if (item.hasComponent(ExtraUnderNameComponent.class)) {
			item.getComponent(ExtraUnderNameComponent.class).getDisplays()
					.forEach(display -> section.line(LoreText.darkGray(display)));
		}

		ItemType type = item.getAttributeHandler().getPotentialType();
		if (type != null && CollectionCategories.getCategory(type) != null) {
			section.line(Text.key("items.lore.collection_item"));
		}
	}

	private static void fillBreakingPower(LoreText lore) {
		ItemAttributeHandler handler = lore.item().getAttributeHandler();
		if (!handler.isMiningTool()) return;

		lore.section(LoreText.Sections.BREAKING_POWER)
				.line(Text.key("items.lore.breaking_power", handler.getBreakingPower()));
	}

	private static void fillStatistics(LoreText lore, Rarity rarity) {
		SkyBlockItem item = lore.item();
		ItemAttributeHandler handler = item.getAttributeHandler();
		ItemStatistics statistics = handler.getStatistics();
		ItemStatistics gemstones = Gemstone.getStatistics(item);
		if (lore.viewer() != null) statistics = ItemStatistics.add(statistics, WeaponPassives.statistics(lore.viewer(), item));
		TextBody.Section section = lore.section(LoreText.Sections.STATS);

		if (AccessoryPower.isAccessory(item)) {
			int multiplier = AccessoryRegistry.powerMultiplier(handler.getPotentialType());
			int power = AccessoryPower.of(item);
			if (power > 0) section.line(Text.of("<7>Accessory Power: <6>+{}{}", power,
					multiplier > 1 ? " (" + multiplier + "x)" : ""));
		}

		for (ItemStatistic statistic : item.hasComponent(AccessoryComponent.class)
				? RENDERED_ACCESSORY_STATISTICS : RENDERED_STATISTICS) {
			Text line = statisticLine(item, statistic, statistics.getOverall(statistic), handler.getReforge(), rarity,
					gemstones.getOverall(statistic), lore.viewer());
			if (line != null) section.line(line);
		}

		if (item.hasComponent(ShortBowComponent.class)) {
			section.line(Text.key("items.lore.shot_cooldown",
					item.getComponent(ShortBowComponent.class).getCooldown()));
		}
	}

	private static @Nullable Text statisticLine(SkyBlockItem item, ItemStatistic statistic, double overallValue,
												Reforge reforge, Rarity rarity, double gemstoneValue,
												@Nullable SkyBlockPlayer viewer) {
		if (!statistic.isRendered()) return null;

		double reforgeValue = 0;
		if (reforge != null) {
			reforgeValue = reforge.getAfterCalculation(ItemStatistics.empty(), rarity.ordinal() + 1).getOverall(statistic);
			overallValue += reforgeValue;
		}
		overallValue += gemstoneValue;

		double hpbValue = 0;
		ItemAttributeHotPotatoBookData.HotPotatoBookData hotPotatoBookData = item.getAttributeHandler().getHotPotatoBookData();
		if (hotPotatoBookData.hasAppliedItem()) {
			for (Map.Entry<ItemStatistic, Double> entry : hotPotatoBookData.getPotatoType().stats.entrySet()) {
				if (entry.getKey() == statistic) hpbValue += entry.getValue() * hotPotatoBookData.getTotalAmount();
			}
		}
		overallValue += hpbValue;
		overallValue += ItemModifier.statisticsOf(item).getOverall(statistic);

		if (overallValue == 0) return null;

		String name = StringUtility.toNormalCase(statistic.getDisplayName());
		TextColor colour = statistic.getLoreColor();
		Text line = statistic.getIsPercentage()
				? Text.of("<7>{}: <color:{}>{}%", name, colour, amount(overallValue))
				: Text.of("<7>{}: <color:{}>{}{}", name, colour, overallValue < 0 ? "" : "+", amount(overallValue));

		long hotPotato = Math.round(hpbValue);
		line = line.appendIf(hpbValue != 0, "<e> ({}{})", hotPotato >= 1 ? "+" : "", hotPotato);
		line = appendModifiers(line, item, statistic);
		line = line.appendIf(reforgeValue != 0, "<9> ({}{})", reforgeValue > 0 ? "+" : "", amount(reforgeValue));
		line = line.appendIf(gemstoneValue != 0, "<d> (+{})", amount(gemstoneValue));

		if (item.getAttributeHandler().isDungeonItem()) {
			int catacombsLevel = viewer == null ? 0 : viewer.getDungeonData().catacombsLevel();
			double dungeonValue = DungeonStatistics.boost(item, ItemStatistics.empty().addBase(statistic, overallValue), catacombsLevel)
					.getBase(statistic);
			line = line.append(statistic.getIsPercentage() ? "<8> (+{}%)" : "<8> (+{})", amount(dungeonValue));
		}
		return line;
	}

	private static Text appendModifiers(Text line, SkyBlockItem item, ItemStatistic statistic) {
		for (Map.Entry<ItemType, Integer> applied : item.getAttributeHandler().getAppliedUpgrades().entrySet()) {
			ItemModifier modifier = ItemModifier.of(applied.getKey());
			if (modifier == null || !modifier.getStatistics().containsKey(statistic)) continue;
			String value = amount(modifier.getStatistics().get(statistic) * applied.getValue());
			line = line.append(switch (modifier) {
				case THE_ART_OF_WAR, THE_ART_OF_PEACE -> "<6> [+{}]";
				case FARMING_FOR_DUMMIES -> "<2> (+{})";
				default -> "<9> [+{}]";
			}, value);
		}
		return line;
	}

	private static String amount(double value) {
		return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US))
				.format(BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP));
	}

	private static void fillGemstones(LoreText lore) {
		SkyBlockItem item = lore.item();
		if (!item.hasComponent(GemstoneComponent.class)) return;

		lore.section(LoreText.Sections.GEMSTONES).line(GemstoneSlots.getLore(item));
	}

	private static void fillPotion(LoreText lore) {
		ItemAttributePotionData.PotionData potionData = lore.item().getAttributeHandler().getPotionData();
		if (potionData == null) return;

		PotionEffectType effectType = PotionEffectType.fromName(potionData.getEffectType());
		if (effectType == null || effectType.getCategory() == null) return;

		String durationStr = "";
		if (potionData.getBaseDurationSeconds() > 0) {
			int totalSeconds = potionData.getBaseDurationSeconds();
			durationStr = " (" + totalSeconds / 60 + ":" + String.format("%02d", totalSeconds % 60) + ")";
		}

		TextBody.Section section = lore.section(LoreText.Sections.POTION);
		section.line(Text.parseLenient(effectType.getColor()
				+ effectType.getLevelDisplay(potionData.getLevel()) + durationStr));

		String description = new ActiveEffect(effectType, potionData.getLevel(),
				Brew.fromName(potionData.getBrew())).description();
		if (!description.isEmpty()) section.line(LoreText.gray(description));
	}

	private static void fillEnchantments(LoreText lore) {
		List<Text> lines = enchantmentLines(lore.item(), lore.viewer());
		if (lines.isEmpty()) return;
		TextBody.Section section = lore.section(LoreText.Sections.ENCHANTS);
		lines.forEach(section::line);
	}

	public static List<Text> enchantmentLines(SkyBlockItem item, @Nullable SkyBlockPlayer viewer) {
		if (!item.hasComponent(EnchantableComponent.class)) return List.of();
		if (!item.getComponent(EnchantableComponent.class).showEnchantLores()) return List.of();
		List<SkyBlockEnchantment> enchantments = item.getAttributeHandler().getEnchantments()
				.sorted(Comparator.comparing((SkyBlockEnchantment enchantment) -> !enchantment.type().isUltimate())
						.thenComparing(enchantment -> enchantment.type().getName())).toList();
		if (enchantments.size() >= 4) return compactEnchantmentLines(enchantments, viewer);

		List<Text> lines = new ArrayList<>();
		for (SkyBlockEnchantment enchantment : enchantments) {
			lines.add(enchantmentTitle(enchantment, viewer).append(stackingProgress(item, enchantment)));
			if (viewer == null) continue;
			lines.addAll(Text.of("<7><wrap:34>{}</wrap>",
					Text.parseLenient(enchantment.type().getDescription(enchantment.level(), viewer))).lines());
		}
		return lines;
	}

	private static List<Text> compactEnchantmentLines(List<SkyBlockEnchantment> enchantments, @Nullable SkyBlockPlayer viewer) {
		Text separator = Text.of("<9>, ");
		List<Text> lines = new ArrayList<>();
		List<Text> current = new ArrayList<>();
		int length = 0;
		for (SkyBlockEnchantment enchantment : enchantments) {
			Text name = enchantmentTitle(enchantment, viewer);
			int nameLength = name.plain().length();
			if (!current.isEmpty() && length + 2 + nameLength > 34) {
				lines.add(Text.join(separator, current));
				current = new ArrayList<>();
				length = 0;
			}
			length += current.isEmpty() ? nameLength : nameLength + 2;
			current.add(name);
		}
		lines.add(Text.join(separator, current));
		return lines;
	}

	/** Enchantments the viewer's Enchanting level is too low for are greyed out. */
	private static Text enchantmentTitle(SkyBlockEnchantment enchantment, @Nullable SkyBlockPlayer viewer) {
		boolean usable = viewer == null || enchantment.isUsableBy(viewer);
		String color = !usable ? "<7>" : enchantment.type().isUltimate() ? "<d><l>" : "<9>";
		return Text.of(color + "{} {:roman}", enchantment.type().getName(), enchantment.level());
	}

	private static Text stackingProgress(SkyBlockItem item, SkyBlockEnchantment enchantment) {
		return enchantment.type().getEnch() instanceof StackingEnchant
				? Text.of(" <8>{:,}", item.getAttributeHandler().getStackingProgress(enchantment.type()))
				: Text.empty();
	}

	private static void fillRune(LoreText lore) {
		ItemAttributeRuneInfusedWith.RuneData runeData = lore.item().getAttributeHandler().getRuneData();
		if (runeData == null || !runeData.hasRune()) return;

		RuneComponent runeComponent = new SkyBlockItem(runeData.getRuneType()).getComponent(RuneComponent.class);
		lore.section(LoreText.Sections.RUNE)
				.line(Text.parseLenient(runeComponent.getDisplayName(runeData.getRuneType(), runeData.getLevel())));
	}

	private static void fillCustomLore(LoreText lore) {
		SkyBlockItem item = lore.item();
		if (!item.hasComponent(LoreUpdateComponent.class)) return;

		LoreConfig loreConfig = item.getComponent(LoreUpdateComponent.class).getHandler();
		if (loreConfig == null)
			throw new RuntimeException("Lore update handler is null for " + item.getAttributeHandler().getTypeAsString());
		if (loreConfig.loreGenerator() == null) return;

		TextBody.Section section = lore.section(loreConfig.location() == LoreConfig.LoreConfigLocation.AFTER_ABILITY
				? LoreText.Sections.CUSTOM_AFTER_ABILITY
				: LoreText.Sections.CUSTOM_BEFORE_ABILITY);
		loreConfig.loreGenerator().apply(item, lore.viewer()).forEach(line -> section.line(LoreText.gray(line)));
	}

	private static void fillConfigLore(LoreText lore) {
		List<String> configLore = lore.item().getConfigLore();
		if (configLore == null) return;

		TextBody.Section section = lore.section(LoreText.Sections.CONFIG_LORE);
		SackComponent sack = lore.item().hasComponent(SackComponent.class)
				? lore.item().getComponent(SackComponent.class) : null;
		configLore.forEach(line -> section.line(LoreText.gray(sack == null ? line : sack.withCapacity(lore.item(), line))));
	}

	/**
	 * The Blaze slayer daggers' bonuses, abilities and current mode. SkyHanni reads the
	 * {@code Attuned: Ashen} line from the inventory to know a dagger's mode.
	 */
	private static void fillBlazeDagger(LoreText lore) {
		List<Text> lines = net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers.lore(lore.item());
		if (lines.isEmpty()) return;

		TextBody.Section section = lore.section(LoreText.Sections.ABILITIES).child("blaze_dagger").separated();
		lines.forEach(section::line);
	}

	private static void fillPickaxeAbility(LoreText lore) {
		SkyBlockPlayer viewer = lore.viewer();
		if (viewer == null || !HotmAbilityService.isPickaxe(lore.item())) return;
		TreeNodeDefinition ability = HotmAbilityService.selectedAbility(viewer);
		if (ability == null) return;

		TextBody.Section section = lore.section(LoreText.Sections.ABILITIES).child("pickaxe_ability").separated();
		int core = HotmService.level(viewer, HotmService.node("core_of_the_mountain"));
		ability.renderLore(1, HotmService.data(viewer).getTier(), core).stream()
				.dropWhile(String::isEmpty)
				.forEach(line -> section.line(Text.of(line)));
	}

	private static void fillAxeAbility(LoreText lore) {
		SkyBlockPlayer viewer = lore.viewer();
		if (viewer == null || !lore.item().hasComponent(AxeComponent.class)) return;
		TreeNodeDefinition ability = HotfAbilityService.selectedAbility(viewer);
		if (ability == null) return;

		TextBody.Section section = lore.section(LoreText.Sections.ABILITIES).child("axe_ability").separated();
		ability.renderLore(1, HotfService.tier(viewer), HotfService.activeTree(viewer).level(HotfService.CENTER))
				.forEach(line -> section.line(Text.of(line)));
	}

	private static void fillAbilities(LoreText lore) {
		SkyBlockItem item = lore.item();
		List<RegisteredAbility> itemAbilities = AbilityComponent.of(item);
		ItemModifier scroll = ItemModifier.appliedOf(item, ItemModifier.Group.POWER_SCROLL);

		TextBody.Section abilities = lore.section(LoreText.Sections.ABILITIES);
		int index = 0;
		for (RegisteredAbility ability : itemAbilities) {
			TextBody.Section section = abilities.child("ability_" + index++).separated();

			Text label = Text.key("items.lore.ability_label",
					Text.parseLenient(ability.getName()),
					ability.getActivation().getDisplay());
			section.line(scroll == null ? label : Text.of(scrollColour(scroll) + "⦾ {}", label));
			Text.of("<7><wrap:40>{}</wrap>",
							Text.parseLenient(ability.getDescription().apply(lore.viewer(), item)))
					.lines().forEach(section::line);

			String costDisplay = ability.getCost().getLoreDisplay(item);
			if (costDisplay != null) section.line(Text.parseLenient(costDisplay));

			if (ability.getCooldownTicks() >= 20) {
				section.line("<key:'items.lore.ability_cooldown':'{}'>",
						StringUtility.decimalify(ability.getCooldownTicks() / 20D, 1));
			}
		}
	}

	private static String scrollColour(ItemModifier scroll) {
		return switch (scroll) {
			case RUBY_POWER_SCROLL -> "<c>";
			case SAPPHIRE_POWER_SCROLL -> "<b>";
			case JASPER_POWER_SCROLL -> "<d>";
			case AMETHYST_POWER_SCROLL -> "<5>";
			case AMBER_POWER_SCROLL -> "<6>";
			default -> "<f>";
		};
	}

	private static void fillStatsBook(LoreText lore) {
		SkyBlockItem item = lore.item();
		if (ItemModifier.BOOK_OF_STATS.countOn(item) == 0) return;
		lore.section(LoreText.Sections.CUSTOM_AFTER_ABILITY).line(Text.of(item.hasComponent(HotPotatoableComponent.class)
				? "<f>Kills: <6>{}" : "<f>Crops: <6>{}", StringUtility.commaify(item.getAttributeHandler().getStatsBookCount())));
	}

	private static void fillFullSetBonus(LoreText lore) {
		SkyBlockItem item = lore.item();
		ItemType itemType = item.getAttributeHandler().getPotentialType();
		SkyBlockPlayer viewer = lore.viewer();

		Set<ItemType> wornItems = EnumSet.noneOf(ItemType.class);
		if (viewer != null && viewer.isWearingItem(item)) {
			wornItems.addAll(ArmorSetContext.getWornItems(viewer));
		}

		TextBody.Section section = lore.section(LoreText.Sections.FULL_SET_BONUS);
		boolean first = true;
		for (ArmorSetRegistry registry : ArmorSetRegistry.getArmorSets(itemType)) {
			ArmorSet armorSet = registry.create();
			ArmorSetContext context = ArmorSetContext.forLore(registry, viewer, wornItems, itemType);
			for (ArmorSetEffect effect : armorSet.getEffects()) {
				if (!effect.isRelevantTo(itemType)) continue;
				int requiredPieces = effect.getRequiredItems().isEmpty()
						? effect.getRequiredPieces(context)
						: effect.getRequiredItems().size();
				int activePieces = effect.getRequiredItems().isEmpty()
						? context.wornPieces()
						: (int) effect.getRequiredItems().stream().filter(wornItems::contains).count();
				List<String> description = effect.getDescription(context, item);
				if (description.isEmpty()) continue;
				if (!first) section.line(Text.empty());
				first = false;
				if (requiredPieces > 1) {
					section.line(Text.key("items.lore.armor_bonus", effect.getType().getDisplayName(), effect.getName(), activePieces, requiredPieces));
				} else if (!effect.getName().isEmpty()) {
					section.line(Text.key("items.lore.armor_piece_bonus", effect.getType().getDisplayName(), effect.getName()));
				}
				description.forEach(line -> section.line(Text.parseLenient("<gray>" + line)));
			}
		}
	}

	private static void fillReforgeBonus(LoreText lore) {
		Reforge reforge = lore.item().getAttributeHandler().getReforge();
		if (!lore.item().hasComponent(ReforgableComponent.class) || reforge == null || reforge.getBonus().isEmpty()) return;

		TextBody.Section section = lore.section(LoreText.Sections.REFORGE_BONUS);
		reforgeBonusLines(lore.item(), reforge).forEach(section::line);
	}

	public static List<Text> reforgeBonusLines(SkyBlockItem item, Reforge reforge) {
		List<Text> lines = new ArrayList<>();
		lines.add(Text.of("<9>{} Bonus", reforge.getName()));
		reforge.getBonus().forEach(line -> lines.add(LoreText.gray(line)));
		if (reforge.getId().equals("Chomp")) {
			lines.add(Text.of("<7>Current Reduction: <c>-{}% ❤", ReforgeBonuses.lavaSeaCreatureReduction(item)));
		}
		return lines;
	}

	private static void fillRecipes(LoreText lore) {
		if (!lore.item().hasComponent(RightClickRecipeComponent.class)) return;

		lore.section(LoreText.Sections.RECIPES).line(Text.key("items.lore.right_click_recipes"));
	}

	private static void fillReforgeable(LoreText lore) {
		if (!lore.item().hasComponent(ReforgableComponent.class)) return;

		lore.section(LoreText.Sections.REFORGEABLE).line(Text.key("items.lore.reforgeable"));
	}

	private static void fillRequirements(LoreText lore) {
		SkyBlockPlayer viewer = lore.viewer();
		if (viewer == null || !lore.item().hasComponent(ItemRequirementsComponent.class)) return;

		TextBody.Section section = lore.section(LoreText.Sections.REQUIREMENTS);
		lore.item().getComponent(ItemRequirementsComponent.class).getRequirements().stream()
				.filter(requirement -> !requirement.isMet(viewer))
				.forEach(requirement -> section.line(requirement.lore()));
	}

	private static void fillSoulbound(LoreText lore) {
		ItemAttributeSoulbound.SoulBoundData bound = lore.item().getAttributeHandler().getSoulBoundData();
		if (bound == null) return;

		lore.section(LoreText.Sections.SOULBOUND).line(Text.key("items.lore.soulbound", bound.isCoopAllowed()
				? Text.key("items.lore.soulbound_coop_prefix")
				: Text.empty()));
	}

	private static void fillStatsWhenShot(LoreText lore) {
		if (!lore.item().hasComponent(ArrowComponent.class)) return;

		lore.section(LoreText.Sections.STATS_WHEN_SHOT).line(Text.key("items.lore.stats_when_shot"));
	}

	private static void fillUnfinished(LoreText lore) {
		if (!lore.item().hasComponent(NotFinishedYetComponent.class)) return;

		lore.section(LoreText.Sections.UNFINISHED)
				.line(Text.key("items.lore.not_finished"))
				.line(Text.empty());
	}

	private static void fillDyeColor(LoreText lore) {
		String dyeColor = lore.item().getAttributeHandler().getDyeColor();
		if (dyeColor == null) return;

		TextBody.Section section = lore.section(LoreText.Sections.DYE_COLOR);
		if (dyeColor.startsWith("animated:")) {
			String[] colors = dyeColor.split(":");
			section.line(Text.of("<7>Color: <d>Animated <8>({} <7>➜ <8>{}<8>)", colors[1], colors[2]));
		} else {
			section.line(Text.of("<7>Color: <8>{}", dyeColor));
		}
	}

	private static Text displayName(SkyBlockItem item, Material material) {
		if (item.hasComponent(CustomDisplayNameComponent.class)) {
			return item.getComponent(CustomDisplayNameComponent.class).getDisplayName(item);
		}

		ItemAttributePotionData.PotionData potionData = item.getAttributeHandler().getPotionData();
		PotionEffectType effect = potionData != null && potionData.getEffectType() != null
				&& !potionData.getEffectType().equals("WATER")
				? PotionEffectType.fromName(potionData.getEffectType())
				: null;
		if (effect == null) {
			return getConfiguredOrMaterialName(item, material);
		}

		Text effectDisplay = Text.parseLenient(effect.getLevelDisplay(potionData.getLevel()));
		return potionData.isSplash()
				? Text.of("{} <key:items.lore.splash_potion_suffix>", effectDisplay)
				: Text.of("{} <key:items.lore.potion_suffix>", effectDisplay);
	}

	private static Text getConfiguredOrMaterialName(SkyBlockItem item, Material material) {
		String name = item.getConfig() == null ? null : item.getConfig().getName();
		return name == null ? Text.of("{}", Component.translatable(material)) : Text.parseLenient(name);
	}

	private static Component name(SkyBlockItem item, Text displayName, Rarity rarity) {
		return starredName(item, reforgedName(item, displayName)).asComponent()
				.color(rarity.getColor()).decoration(TextDecoration.ITALIC, false);
	}

	private static Text reforgedName(SkyBlockItem item, Text displayName) {
		Reforge reforge = item.getAttributeHandler().getReforge();
		if (!item.hasComponent(ReforgableComponent.class) || reforge == null) return displayName;

		return Text.of("{} ", Text.parseLenient(reforge.getPrefix())).append(displayName);
	}

	private static Text starredName(SkyBlockItem item, Text displayName) {
		int upgradeLevel = item.getAttributeHandler().getUpgradeLevel();
		return upgradeLevel == 0 ? displayName : displayName.append(" {}", ItemUpgrades.stars(item));
	}

	private static Text displayRarity(SkyBlockItem item, Rarity rarity) {
		Component display = rarity.getDisplay();
		if (item.getAttributeHandler().isDungeonItem()) {
			display = display.appendSpace().append(Component.text(
					item.hasComponent(ExtraRarityComponent.class) ? "DUNGEON" : "DUNGEON ITEM"));
		}

		if (item.hasComponent(ExtraRarityComponent.class)) {
			display = display.appendSpace().append(Text.parseLenient(
					item.getComponent(ExtraRarityComponent.class).getExtraRarityDisplay(item)).asComponent());
		}

		Text displayRarity = Text.of("{}", display);

		if (item.getAttributeHandler().isRecombobulated()) {
			displayRarity = Text.of("<color:{0}><k>L</k> {1} <k>L</k>", rarity.getColor(), displayRarity);
		}

		return displayRarity;
	}
}
