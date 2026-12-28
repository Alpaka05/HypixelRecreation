package net.swofty.type.skyblockgeneric.item.upgrade;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.DungeonConvertibleComponent;
import net.swofty.type.skyblockgeneric.item.components.SalvageableComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.EssenceRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.ItemRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.RequirementType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Star upgrades, prestiging and salvaging of items that carry an {@link UpgradesComponent}. */
public final class ItemUpgrades {
    private static final Set<String> TYPE_BOUND_ATTRIBUTES = Set.of("item_type", "statistics", "rarity", "upgrade_level");

    private static final int DUNGEON_SALVAGE_PER_STAR = 2;

    private ItemUpgrades() {
    }

    /** What the next upgrade of an item costs and what the item turns into. */
    public record NextUpgrade(List<UpgradeRequirement> requirements, SkyBlockItem result, boolean prestige) {
    }

    public static @Nullable NextUpgrade next(SkyBlockItem item) {
        if (item.getAmount() != 1 || !item.hasComponent(UpgradesComponent.class)) return null;
        UpgradesComponent upgrades = item.getComponent(UpgradesComponent.class);
        int nextLevel = item.getAttributeHandler().getUpgradeLevel() + 1;

        for (UpgradesComponent.UpgradeLevel level : upgrades.getLevels()) {
            if (level.level() != nextLevel) continue;
            SkyBlockItem result = item.clone();
            result.getAttributeHandler().setUpgradeLevel(nextLevel);
            return new NextUpgrade(level.requirements(), result, false);
        }

        UpgradesComponent.Prestige prestige = upgrades.getPrestige();
        return prestige == null ? null : new NextUpgrade(prestige.requirements(), prestiged(item, prestige.item()), true);
    }

    /** What converting an item into a Dungeon item costs, or null if that is not possible or already done. */
    public static @Nullable UpgradeRequirement dungeonConversion(SkyBlockItem item) {
        return item.getAmount() == 1 && item.hasComponent(DungeonConvertibleComponent.class)
                && !item.getAttributeHandler().isDungeonItem()
                ? item.getComponent(DungeonConvertibleComponent.class).getCost() : null;
    }

    private static SkyBlockItem prestiged(SkyBlockItem item, ItemType type) {
        SkyBlockItem result = new SkyBlockItem(type);
        for (ItemAttribute attribute : item.attributes) {
            if (TYPE_BOUND_ATTRIBUTES.contains(attribute.getKey())) continue;
            result.getAttribute(attribute.getKey()).setValue(attribute.getValue());
        }
        return result;
    }

    public static boolean canAfford(SkyBlockPlayer player, List<UpgradeRequirement> requirements) {
        return requirements.stream().allMatch(requirement -> isMet(player, requirement));
    }

    public static boolean isMet(SkyBlockPlayer player, UpgradeRequirement requirement) {
        return switch (requirement.requirementData()) {
            case EssenceRequirement(String name, int amount) -> {
                Essence essence = Essence.byName(name);
                yield essence != null && essence.get(player) >= amount;
            }
            case ItemRequirement(ItemType item, int amount) -> player.getAmountInInventory(item) >= amount;
            case Integer coins -> player.getCoins() >= coins;
            default -> false;
        };
    }

    public static boolean pay(SkyBlockPlayer player, List<UpgradeRequirement> requirements) {
        if (!canAfford(player, requirements)) return false;
        for (UpgradeRequirement requirement : requirements) {
            switch (requirement.requirementData()) {
                case EssenceRequirement(String name, int amount) -> Essence.byName(name).add(player, -amount);
                case ItemRequirement(ItemType item, int amount) -> player.takeItem(item, amount);
                case Integer coins -> player.removeCoins(coins);
                default -> throw new IllegalStateException("Unknown requirement " + requirement);
            }
        }
        return true;
    }

    /** The salvage rewards of an item including half of what was spent on its stars, empty if it cannot be salvaged. */
    public static List<UpgradeRequirement> salvageRewards(SkyBlockItem item) {
        Map<String, Integer> essences = new LinkedHashMap<>();
        Map<ItemType, Integer> items = new LinkedHashMap<>();
        if (item.hasComponent(SalvageableComponent.class)) {
            collect(item.getComponent(SalvageableComponent.class).getRewards(), essences, items);
        }

        int upgradeLevel = item.getAttributeHandler().getUpgradeLevel();
        if (upgradeLevel > 0 && item.hasComponent(UpgradesComponent.class)) {
            Map<String, Integer> spentEssences = new LinkedHashMap<>();
            Map<ItemType, Integer> spentItems = new LinkedHashMap<>();
            item.getComponent(UpgradesComponent.class).getLevels().stream()
                    .filter(level -> level.level() <= upgradeLevel)
                    .forEach(level -> collect(level.requirements(), spentEssences, spentItems));
            spentEssences.forEach((essence, amount) -> essences.merge(essence, amount / 2, Integer::sum));
            spentItems.forEach((type, amount) -> items.merge(type, amount / 2, Integer::sum));
        }

        if (item.getAttributeHandler().isDungeonItem()) {
            essences.replaceAll((_, amount) -> amount + upgradeLevel * DUNGEON_SALVAGE_PER_STAR);
        }

        List<UpgradeRequirement> rewards = new ArrayList<>();
        essences.forEach((essence, amount) -> {
            if (amount > 0) rewards.add(new UpgradeRequirement(RequirementType.ESSENCE, new EssenceRequirement(essence, amount)));
        });
        items.forEach((type, amount) -> {
            if (amount > 0) rewards.add(new UpgradeRequirement(RequirementType.ITEM, new ItemRequirement(type, amount)));
        });
        return rewards;
    }

    private static void collect(List<UpgradeRequirement> requirements, Map<String, Integer> essences, Map<ItemType, Integer> items) {
        for (UpgradeRequirement requirement : requirements) {
            switch (requirement.requirementData()) {
                case EssenceRequirement(String essence, int amount) -> essences.merge(essence, amount, Integer::sum);
                case ItemRequirement(ItemType item, int amount) -> items.merge(item, amount, Integer::sum);
                default -> {
                }
            }
        }
    }

    public static void give(SkyBlockPlayer player, List<UpgradeRequirement> rewards) {
        for (UpgradeRequirement reward : rewards) {
            switch (reward.requirementData()) {
                case EssenceRequirement(String name, int amount) -> {
                    Essence essence = Essence.byName(name);
                    if (essence != null) essence.add(player, amount);
                }
                case ItemRequirement(ItemType item, int amount) -> player.addAndUpdateItem(item, amount);
                default -> {
                }
            }
        }
    }

    public static Text describe(UpgradeRequirement requirement) {
        return switch (requirement.requirementData()) {
            case EssenceRequirement(String essence, int amount) ->
                    Text.of("<d>{} Essence <8>x{}", StringUtility.toNormalCase(essence), StringUtility.commaify(amount));
            case ItemRequirement(ItemType item, int amount) ->
                    Text.of("{} <8>x{}", new SkyBlockItem(item).getDisplayNameText(), StringUtility.commaify(amount));
            case Integer coins -> Text.of("<6>{} Coins", StringUtility.commaify(coins));
            default -> Text.empty();
        };
    }

    private static final String[] MASTER_STARS = {"➊", "➋", "➌", "➍", "➎"};

    public static Text stars(SkyBlockItem item) {
        int masterStars = ItemModifier.masterStars(item);
        Text stars = stars(item.getAttributeHandler().getUpgradeLevel());
        return masterStars == 0 ? stars : stars.append("<c>{}", MASTER_STARS[masterStars - 1]);
    }

    /** Five stars at most; gold for the first five levels, recoloured pink and then aqua beyond that. */
    public static Text stars(int upgradeLevel) {
        if (upgradeLevel <= 0) return Text.empty();
        String[] colours = {"<6>", "<d>", "<b>"};
        int rank = Math.min((upgradeLevel - 1) / 5, colours.length - 1);
        int recoloured = upgradeLevel - rank * 5;
        String markup = colours[rank] + "✪".repeat(recoloured);
        if (rank > 0 && recoloured < 5) markup += colours[rank - 1] + "✪".repeat(5 - recoloured);
        return Text.of(markup);
    }
}
