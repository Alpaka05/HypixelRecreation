package net.swofty.type.skyblockgeneric.item.handlers.pet;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointKat;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.KatComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

@UtilityClass
public class KatService {
    private static final String KATS_FAVORITE = "U34";

    /** What Kat takes for the next rarity of the pet, or null if she can't upgrade it. */
    public static @Nullable KatUpgrade upgradeOf(SkyBlockItem pet) {
        var upgrades = pet.getComponent(PetComponent.class).getKatUpgrades();
        return upgrades == null ? null : upgrades.getForRarity(pet.getAttributeHandler().getRarity().upgrade());
    }

    public static int coins(SkyBlockItem pet, KatUpgrade upgrade) {
        return upgrade.coinsAtLevel(pet.getAttributeHandler().getPetData()
                .getAsLevel(pet.getAttributeHandler().getRarity()));
    }

    public static long duration(SkyBlockPlayer player, KatUpgrade upgrade) {
        return Math.round(upgrade.time() * (1 - AttributeEffectService.value(player, KATS_FAVORITE) / 100));
    }

    public static int requiredTaming(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 5;
            case EPIC -> 10;
            case LEGENDARY -> 20;
            default -> 25;
        };
    }

    public static boolean hasTaming(SkyBlockPlayer player, SkyBlockItem pet) {
        return player.getSkills().getCurrentLevel(SkillCategories.TAMING)
                >= requiredTaming(pet.getAttributeHandler().getRarity().upgrade());
    }

    public static boolean hasItems(SkyBlockPlayer player, KatUpgrade upgrade) {
        return upgrade.items().entrySet().stream()
                .allMatch(item -> player.getAmountInInventory(item.getKey()) >= item.getValue());
    }

    /** Pays for the upgrade and leaves the pet with Kat. The caller has already taken it from the player. */
    public static boolean hire(SkyBlockPlayer player, SkyBlockItem pet) {
        KatUpgrade upgrade = upgradeOf(pet);
        if (upgrade == null || player.getKatData().getPet() != null || !hasTaming(player, pet)
                || player.getCoins() < coins(pet, upgrade) || !hasItems(player, upgrade)) return false;

        upgrade.items().forEach(player::takeItem);
        player.removeCoins(coins(pet, upgrade));
        player.getKatData().setKatMap(System.currentTimeMillis() + duration(player, upgrade), pet);
        save(player);
        return true;
    }

    public static long timeLeft(SkyBlockPlayer player) {
        return Math.max(0, player.getKatData().getFinishTime() - System.currentTimeMillis());
    }

    public static void skipTime(SkyBlockPlayer player, KatComponent gift) {
        DatapointKat.PlayerKat kat = player.getKatData();
        kat.setFinishedTime(kat.getFinishTime() - Duration.ofDays(gift.getReducedDays()).toMillis());
        save(player);
    }

    /** Hands the finished pet back at its new rarity. */
    public static SkyBlockItem collect(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getKatData().getPet();
        player.getKatData().katMap().clear();
        save(player);
        pet.getAttributeHandler().setRarity(pet.getAttributeHandler().getRarity().upgrade());
        player.addAndUpdateItem(pet);
        return pet;
    }

    private static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.KAT, DatapointKat.class).setValue(player.getKatData());
    }
}
