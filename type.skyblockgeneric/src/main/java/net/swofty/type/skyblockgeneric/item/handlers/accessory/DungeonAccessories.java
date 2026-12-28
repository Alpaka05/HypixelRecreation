package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.EssenceRequirement;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.potion.PotionEffectService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** The Infinipot, which drinks a Dungeon Potion at the start of a run, and the Catacombs Gobbler, which salvages drops. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DungeonAccessories {
    private static final String CHOICE_ATTRIBUTE = "accessory_filter";
    private static final int DUNGEON_POTION_LEVELS = 7;
    private static final int DUNGEON_POTION_COST_PER_LEVEL = 5_000;
    private static final double GOBBLED_ESSENCE_SHARE = 0.1;
    private static final List<Rarity> GOBBLED_RARITIES =
            List.of(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY);

    /** @param id stored on the accessory, empty for nothing */
    public record Choice(String id, String displayName, Material icon) {
    }

    public static List<Choice> choices(ItemType accessory) {
        Stream<Choice> choices = accessory == ItemType.INFINIPOT
                ? IntStream.rangeClosed(1, DUNGEON_POTION_LEVELS).mapToObj(level -> new Choice(String.valueOf(level),
                        "<a>Dungeon " + StringUtility.getAsRomanNumeral(level) + " Potion", Material.POTION))
                : GOBBLED_RARITIES.stream().map(rarity -> new Choice(rarity.name(),
                        "<" + rarity.getColor().asHexString() + ">" + rarity.getDisplay(), Material.PAPER));
        return Stream.concat(Stream.of(new Choice("", "<c>None", Material.BARRIER)), choices).toList();
    }

    public static Choice chosen(SkyBlockItem accessory) {
        String id = (String) accessory.getAttribute(CHOICE_ATTRIBUTE).getValue();
        List<Choice> choices = choices(accessory.getAttributeHandler().getPotentialType());
        return choices.stream().filter(choice -> choice.id().equals(id)).findFirst().orElse(choices.getFirst());
    }

    public static void choose(SkyBlockItem accessory, Choice choice) {
        accessory.getAttribute(CHOICE_ATTRIBUTE).setValue(choice.id());
    }

    public static List<String> lore(SkyBlockItem item, @Nullable SkyBlockPlayer viewer) {
        boolean potion = item.getAttributeHandler().getPotentialType() == ItemType.INFINIPOT;
        return List.of((potion ? "<7>Selected Potion: " : "<7>Selected Rarity: ") + chosen(item).displayName(),
                "", "<e>Right-click to configure!");
    }

    /** Uses up the selected potion or buys it from the purse when the player has none. */
    public static void drinkSelectedPotion(SkyBlockPlayer player) {
        SkyBlockItem infinipot = active(player, ItemType.INFINIPOT);
        if (infinipot == null || chosen(infinipot).id().isEmpty()) return;
        int level = Integer.parseInt(chosen(infinipot).id());
        ItemType type = ItemType.valueOf("DUNGEON_POTION_" + level);
        if (player.takeItem(type, 1) == null) {
            int cost = level * DUNGEON_POTION_COST_PER_LEVEL;
            if (player.getCoins() < cost) {
                player.sendMessage("<c>You don't have enough coins for your Infinipot!");
                return;
            }
            player.removeCoins(cost);
        }
        PotionEffectService.applyToPlayer(player, new SkyBlockItem(type).getAttributeHandler().getPotionData());
    }

    /** @return whether the Catacombs Gobbler took the drop */
    public static boolean gobble(SkyBlockPlayer player, SkyBlockItem drop) {
        SkyBlockItem gobbler = active(player, ItemType.CATACOMBS_GOBBLER);
        if (gobbler == null || chosen(gobbler).id().isEmpty()
                || !drop.getAttributeHandler().getRarity().isAtMost(Rarity.valueOf(chosen(gobbler).id()))) return false;
        List<UpgradeRequirement> rewards = ItemUpgrades.salvageRewards(drop);
        if (rewards.isEmpty()) return false;
        for (UpgradeRequirement reward : rewards) {
            if (!(reward.requirementData() instanceof EssenceRequirement(String name, int amount))) continue;
            Essence essence = Essence.byName(name);
            if (essence != null) essence.add(player, Math.max(1, (int) (amount * GOBBLED_ESSENCE_SHARE)));
        }
        return true;
    }

    private static @Nullable SkyBlockItem active(SkyBlockPlayer player, ItemType type) {
        return player.getStatistics().getActiveAccessoryItems().stream()
                .filter(item -> item.getAttributeHandler().getPotentialType() == type).findFirst().orElse(null);
    }
}
