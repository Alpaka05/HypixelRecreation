package net.swofty.type.skyblockgeneric.crimson;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** What a player has achieved against Kuudra, and what that unlocks. */
@UtilityClass
public class KuudraProgress {
    private static final String ACHIEVEMENT = "skyblock.kuudra_conundrum";

    public static boolean hasCompleted(SkyBlockPlayer player, KuudraTier tier) {
        return CrimsonIsleService.getData(player).getKuudraCompletions(tier) > 0;
    }

    /** The unmet requirements for entering {@code tier}, empty if the player may fight it. */
    public static List<String> missingRequirements(SkyBlockPlayer player, KuudraTier tier) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        List<String> missing = new ArrayList<>();
        if (tier == KuudraTier.BASIC) {
            if (data.getFaction() == null) missing.add("Have Elle take you to Kuudra!");
            return missing;
        }
        if (tier == KuudraTier.HOT && !hasCompleted(player, KuudraTier.BASIC)) missing.add("Complete the main quest!");
        int reputation = Arrays.stream(CrimsonFaction.values()).mapToInt(data::getReputation).max().orElse(0);
        if (reputation < tier.getRequiredReputation()) {
            missing.add(tier.getRequiredReputation() + " Reputation with Fire Mages or Barbarians.");
        }
        if (!hasCompleted(player, KuudraTier.values()[tier.ordinal() - 1])) missing.add("Beat the previous tier.");
        return missing;
    }

    public static void complete(SkyBlockPlayer player, KuudraTier tier) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        int before = data.getKuudraCollection();
        boolean first = data.getKuudraCompletions().merge(tier, 1, Integer::sum) == 1;
        CrimsonIsleService.save(player, data);

        if (first) player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getCause("kuudra-" + tier.name()));
        player.getAchievementHandler().completeAchievement(ACHIEVEMENT);
        int after = data.getKuudraCollection();
        for (KuudraCollection reached : KuudraCollection.values()) {
            if (before < reached.getRequired() && after >= reached.getRequired()) reward(player, reached);
        }
    }

    /** A chunk lifts the equipped Kuudra Pet to its own rarity and is kept. */
    public static void upgradePet(SkyBlockPlayer player, SkyBlockItem chunk) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || pet.getAttributeHandler().getPotentialType() != ItemType.KUUDRA_PET) {
            player.sendMessage("<c>You need to equip a Kuudra Pet to use this!");
            return;
        }
        Rarity target = chunk.getAttributeHandler().getRarity();
        if (pet.getAttributeHandler().getRarity().upgrade() != target) {
            player.sendMessage("<c>This chunk can't upgrade your Kuudra Pet!");
            return;
        }
        pet.getAttributeHandler().setRarity(target);
        player.sendMessage("<a>Your <c>Kuudra Pet <a>was upgraded to {}<a>!", Text.of(target.getColor() + "{}", target.getDisplay()));
        player.playSuccessSound();
    }

    private static void reward(SkyBlockPlayer player, KuudraCollection reached) {
        SkyBlockItem item = new SkyBlockItem(ItemType.valueOf(reached.getItemId()));
        if (reached == KuudraCollection.I) item.getAttributeHandler().setRarity(Rarity.COMMON);
        player.sendMessage("<6><l>COLLECTION LEVEL UP</l> <e>Kuudra {}", reached.name());
        player.addAndUpdateItem(item);
        player.addAndUpdateItem(new SkyBlockItem(ItemType.KUUDRA_TEETH, reached.getKuudraTeeth()));
        Essence.CRIMSON.add(player, reached.getCrimsonEssence());
        player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getCause("kuudra-collection-" + reached.name()));
    }
}
