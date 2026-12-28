package net.swofty.type.theend.altar;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/** The Draconic Altar turns dragon gear into Dragon Essence and rarely adds bonus loot. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DraconicSacrifice {
    private static final double BONUS_CHANCE = 0.1135;
    private static final double RESIDUE_SHARE = 10.84;
    private static final double EYE_SHARE = 4.82;
    private static final double HORN_SHARE = 2.41;
    private static final int MINIMUM_FRAGMENTS = 15;
    private static final int MAXIMUM_FRAGMENTS = 20;
    private static final String DRAGON = "_DRAGON_";
    private static final Map<ItemType, Integer> OTHER_ESSENCE = Map.of(
            ItemType.ASPECT_OF_THE_DRAGON, 60,
            ItemType.ENDER_CLOAK, 3,
            ItemType.ENDER_BELT, 3,
            ItemType.ENDER_GAUNTLET, 3);

    record Loot(ItemType item, int amount) {
    }

    /** @return the essence the altar gives for the item, 0 if it does not take it */
    public static int essence(@Nullable ItemType item) {
        if (item == null) return 0;
        int dragon = item.name().indexOf(DRAGON);
        if (dragon < 0) return OTHER_ESSENCE.getOrDefault(item, 0);
        int set = switch (item.name().substring(0, dragon)) {
            case "SUPERIOR" -> 0;
            case "HOLY" -> 1;
            default -> 2;
        };
        return switch (item.name().substring(dragon + DRAGON.length())) {
            case "HELMET" -> new int[]{50, 35, 25}[set];
            case "CHESTPLATE" -> new int[]{80, 50, 40}[set];
            case "LEGGINGS" -> new int[]{70, 45, 35}[set];
            case "BOOTS" -> new int[]{40, 30, 20}[set];
            default -> 0;
        };
    }

    static @Nullable Loot rollBonus(ItemType item, RandomGenerator random) {
        ItemType fragment = ItemType.get(item.name().split(DRAGON)[0] + "_DRAGON_FRAGMENT");
        if (fragment == null && item != ItemType.ASPECT_OF_THE_DRAGON || random.nextDouble() >= BONUS_CHANCE) return null;
        double roll = random.nextDouble(100);
        if (roll < RESIDUE_SHARE) return new Loot(ItemType.RITUAL_RESIDUE, 1);
        if (roll < RESIDUE_SHARE + EYE_SHARE) return new Loot(ItemType.SUMMONING_EYE, 1);
        if (roll < RESIDUE_SHARE + EYE_SHARE + HORN_SHARE) return new Loot(ItemType.DRAGON_HORN, 1);
        return fragment == null ? null : new Loot(fragment, random.nextInt(MINIMUM_FRAGMENTS, MAXIMUM_FRAGMENTS + 1));
    }

    /** Sacrifices the item in the hand of the player. */
    static void sacrificeHeldItem(SkyBlockPlayer player) {
        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        ItemType item = held.getAttributeHandler().getPotentialType();
        int essence = essence(item);
        if (essence == 0) return;

        player.setItemInMainHand(player.getItemInMainHand().consume(1));
        Essence.DRAGON.add(player, essence);
        player.sendMessage("<c><l>SACRIFICE! </l><e>You turned {} <e>into <d>{} Dragon Essence<e>!", coloredName(item), essence);

        Loot bonus = rollBonus(item, ThreadLocalRandom.current());
        if (bonus == null) return;
        player.addAndUpdateItem(bonus.item(), bonus.amount());
        player.sendMessage("<c><l>BONUS LOOT! </l><e>You also received {}{} <e>from your sacrifice!",
                bonus.amount() == 1 ? "" : Text.of("<8>{}x ", bonus.amount()), coloredName(bonus.item()));
    }

    private static Text coloredName(ItemType item) {
        return Text.of("<color:{}>{}", item.rarity.getColor(), item.getDisplayName());
    }
}
