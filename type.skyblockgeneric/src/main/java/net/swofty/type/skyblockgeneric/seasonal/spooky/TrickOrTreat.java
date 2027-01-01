package net.swofty.type.skyblockgeneric.seasonal.spooky;

import lombok.experimental.UtilityClass;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.entity.BlockDisplayEntity;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.LootAffector;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class TrickOrTreat {
    /** Hypixel does not publish the chance to find a chest nor how long it stays. */
    private static final double CHEST_CHANCE = 0.01;
    private static final Duration CHEST_LIFETIME = Duration.ofMinutes(1);
    /** The candy of a Trick or Treater and the odds of the other item Hypixel calls "dropped rarely", the Lucky Hoof. Those of the Spooky Cupcake are not published. */
    static final SkyBlockLootTable CONTENTS = new MobLootTable("TRICK_OR_TREAT_CHEST",
            new MobLootTable.Drop(ItemType.GREEN_CANDY, 8, 100, BestiaryDropRarity.COMMON),
            new MobLootTable.Drop(ItemType.PURPLE_CANDY, 1, 50, BestiaryDropRarity.UNCOMMON),
            new MobLootTable.Drop(ItemType.CANDY_CORN, 1, 3.13, BestiaryDropRarity.RARE),
            new MobLootTable.Drop(ItemType.BAT_PERSON_TALISMAN, 1, 1, BestiaryDropRarity.RARE),
            new MobLootTable.Drop(ItemType.PET_ITEM_SPOOKY_CUPCAKE, 1, 1, BestiaryDropRarity.RARE));

    /** What the chance to find a Trick or Treat Chest is multiplied with for this player. */
    public static double chestChanceMultiplier(SkyBlockPlayer player) {
        return chestChanceMultiplier(player.getStatistics().getActiveAccessories());
    }

    static double chestChanceMultiplier(Set<ItemType> accessories) {
        if (accessories.contains(ItemType.ETERNAL_HOOF)) return 3;
        return accessories.contains(ItemType.LUCKY_HOOF) ? 2 : 1;
    }

    public static void roll(SkyBlockPlayer player, Pos position) {
        if (ThreadLocalRandom.current().nextDouble() < CHEST_CHANCE * chestChanceMultiplier(player)) {
            spawnChest(player, position);
        }
    }

    static void spawnChest(SkyBlockPlayer finder, Pos position) {
        Instance instance = finder.getInstance();
        if (instance == null) return;

        BlockDisplayEntity chest = new BlockDisplayEntity(Block.CHEST, _ -> {
        });
        InteractionEntity clickArea = new InteractionEntity(1, 1, (player, event) -> {
            if (event.getTarget().isRemoved()) return;
            event.getTarget().remove();
            chest.remove();
            open((SkyBlockPlayer) player, position);
        });
        // Only the finder sees the chest and can therefore open it
        chest.setAutoViewable(false);
        clickArea.setAutoViewable(false);
        chest.setInstance(instance, position.withView(0, 0).sub(0.5, 0, 0.5)).thenRun(() -> chest.addViewer(finder));
        clickArea.setInstance(instance, position).thenRun(() -> clickArea.addViewer(finder));
        chest.scheduleRemove(CHEST_LIFETIME);
        clickArea.scheduleRemove(CHEST_LIFETIME);
        finder.sendMessage("<6><l>SPOOKY! <7>A <6>Trick or Treat Chest <7>has appeared!");
    }

    private static void open(SkyBlockPlayer player, Pos position) {
        CONTENTS.roll(player, null, LootAffector.MAGIC_FIND).forEach(record -> {
            player.giveLoot(record.createItem(record.getAmount()), record.getAmount(), position);
            record.getRarity().announcement().announce(player, record.getDisplayName());
        });
    }
}
