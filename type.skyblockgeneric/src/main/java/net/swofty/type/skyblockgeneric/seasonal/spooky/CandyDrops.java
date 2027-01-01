package net.swofty.type.skyblockgeneric.seasonal.spooky;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.black_cat.CandyLoverAbility;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class CandyDrops {
    /** Hypixel does not publish how often ordinary mobs drop candy. */
    private static final double ORDINARY_MOB_CHANCE = 0.05;
    /** The split between Green and Purple Candy of a Bat Piñata. */
    private static final double GREEN_CANDY_SHARE = 0.9;

    /** What the chance of a mob to drop candy is multiplied with for this player. */
    public static double chanceMultiplier(SkyBlockPlayer player) {
        return SpookyFestival.isActive() ? chanceMultiplier(player.getStatistics().getActiveAccessories())
                * blackCatMultiplier(player.getPetData().getEnabledPet()) * ReforgeBonuses.candyMultiplier(player) : 1;
    }

    static double chanceMultiplier(Set<ItemType> accessories) {
        if (accessories.contains(ItemType.CANDY_RELIC)) return 1.2;
        if (accessories.contains(ItemType.CANDY_ARTIFACT)) return 1.15;
        if (accessories.contains(ItemType.CANDY_RING)) return 1.1;
        return accessories.contains(ItemType.CANDY_TALISMAN) ? 1.05 : 1;
    }

    static double blackCatMultiplier(@Nullable SkyBlockItem pet) {
        if (pet == null || pet.getAttributeHandler().getPotentialType() != ItemType.BLACK_CAT_PET) return 1;
        int level = pet.getAttributeHandler().getPetData().getAsLevel(pet.getAttributeHandler().getRarity());
        return 1 + CandyLoverAbility.PERCENT_PER_LEVEL * level / 100;
    }

    public static boolean isCandy(ItemType type) {
        return type == ItemType.GREEN_CANDY || type == ItemType.PURPLE_CANDY;
    }

    public static void roll(SkyBlockPlayer player, SkyBlockMob mob) {
        SkyBlockLootTable table = mob.getLootTable();
        if (table != null && table.getLootTableItems().stream().anyMatch(CandyDrops::isCandy)) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() >= ORDINARY_MOB_CHANCE * chanceMultiplier(player)) return;
        ItemType candy = random.nextDouble() < GREEN_CANDY_SHARE ? ItemType.GREEN_CANDY : ItemType.PURPLE_CANDY;
        player.giveLoot(new SkyBlockItem(candy), 1, mob.getPosition());
    }
}
