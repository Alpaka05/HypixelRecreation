package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.type.skyblockgeneric.utility.RarityValue;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.key.Key;
import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public class PetItemComponent extends SkyBlockItemComponent {
    private static final RarityValue<Integer> REMOVAL_FEE =
            new RarityValue<>(25_000, 50_000, 100_000, 250_000, 500_000, 1_000_000, 2_500_000);

    private final Map<ItemStatistic, Double> flatStatistics;
    private final Map<ItemStatistic, Double> percentStatistics;
    private final double allStatisticsPercent;
    private final double petGrowth;
    private final @Nullable SkillCategories petGrowthSkill;
    private final int deployableDuration;

    public PetItemComponent(Map<ItemStatistic, Double> flatStatistics, Map<ItemStatistic, Double> percentStatistics,
                            double allStatisticsPercent, double petGrowth, @Nullable SkillCategories petGrowthSkill,
                            int deployableDuration) {
        this.flatStatistics = Map.copyOf(flatStatistics);
        this.percentStatistics = Map.copyOf(percentStatistics);
        this.allStatisticsPercent = allStatisticsPercent;
        this.petGrowth = petGrowth;
        this.petGrowthSkill = petGrowthSkill;
        this.deployableDuration = deployableDuration;

        addInheritedComponent(new ExtraRarityComponent("PET ITEM"));
        addInheritedComponent(new ExtraUnderNameComponent("Consumed on use"));
        addInheritedComponent(new TrackedUniqueComponent());
        if (hasEffect()) {
            List<String> lore = new ArrayList<>(getEffectLore());
            lore.add(" ");
            lore.add("<e>Right-click on your summoned pet to");
            lore.add("<e>give it this item!");
            addInheritedComponent(new LoreUpdateComponent(lore, false));
        }
    }

    public static @Nullable PetItemComponent getHeldBy(SkyBlockItem pet) {
        ItemType heldItem = pet.getAttributeHandler().getPetData().getHeldItem();
        if (heldItem == null) return null;
        SkyBlockItem held = new SkyBlockItem(heldItem);
        return held.hasComponent(PetItemComponent.class) ? held.getComponent(PetItemComponent.class) : null;
    }

    public boolean hasEffect() {
        return !flatStatistics.isEmpty() || !percentStatistics.isEmpty() || allStatisticsPercent != 0 || petGrowth != 0
                || deployableDuration != 1;
    }

    /**
     * Gives the item to a summoned pet. An item the pet already holds is returned for a fee.
     */
    public boolean apply(SkyBlockPlayer player, SkyBlockItem item, PetEntityImpl target) {
        if (target.getPlayer() != player || !hasEffect()) return false;

        ItemAttributePetData.PetData petData = target.getPet().getAttributeHandler().getPetData();
        ItemType previous = petData.getHeldItem();
        if (previous != null) {
            int fee = REMOVAL_FEE.getForRarity(new SkyBlockItem(previous).getAttributeHandler().getRarity());
            if (player.getCoins() < fee) {
                player.sendMessage("<c>You don't have enough coins to replace your pet's item!");
                return false;
            }
            player.removeCoins(fee);
        }

        petData.setHeldItem(item.getAttributeHandler().getPotentialType());
        int remaining = item.getAmount() - 1;
        item.setAmount(remaining);
        player.setItemInHand(remaining == 0 ? null : item);
        if (previous != null) player.addAndUpdateItem(previous);
        player.sendMessage("<a>Your pet is now holding {}<a>.", item.getDisplayNameText());
        player.playSound(Sound.sound(Key.key("entity.experience_orb.pickup"), Sound.Source.PLAYER, 1f, 1f));
        return true;
    }

    /** What the summoned pet's item multiplies the duration of deployables with. */
    public static int deployableDuration(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        PetItemComponent heldItem = pet == null ? null : getHeldBy(pet);
        return heldItem == null ? 1 : heldItem.getDeployableDuration();
    }

    public double getPetGrowth(SkillCategories skill) {
        return petGrowthSkill == null || petGrowthSkill == skill ? petGrowth : 0;
    }

    public ItemStatistics applyTo(ItemStatistics petStatistics) {
        ItemStatistics.Builder builder = ItemStatistics.builder();
        for (ItemStatistic statistic : ItemStatistic.values()) {
            double percent = allStatisticsPercent + percentStatistics.getOrDefault(statistic, 0D);
            double value = petStatistics.getOverall(statistic) * (1 + percent / 100)
                    + flatStatistics.getOrDefault(statistic, 0D);
            if (value != 0) builder.withBase(statistic, value);
        }
        return builder.build();
    }

    public List<String> getEffectLore() {
        List<String> lore = new ArrayList<>();
        for (ItemStatistic statistic : ItemStatistic.values()) {
            String tag = "<stat:" + statistic.name().toLowerCase() + ">";
            Double flat = flatStatistics.get(statistic);
            if (flat != null) lore.add("<7>Grants <a>" + (flat < 0 ? "" : "+") + StringUtility.decimalify(flat, 1) + " " + tag + "<7>.");
            Double percent = percentStatistics.get(statistic);
            if (percent != null) lore.add("<7>Increases the pet's " + tag + " <7>by <a>" + StringUtility.decimalify(percent, 1) + "%<7>.");
        }
        if (allStatisticsPercent != 0) {
            lore.add("<7>Increases all pet stats by <a>" + StringUtility.decimalify(allStatisticsPercent, 1) + "%<7>.");
        }
        if (petGrowth != 0) {
            String skill = petGrowthSkill == null ? "" : StringUtility.toNormalCase(petGrowthSkill.name()) + " ";
            lore.add("<7>Gives <a>+" + StringUtility.decimalify(petGrowth, 1) + "% <7>pet exp for " + skill + "Skill XP.");
        }
        if (deployableDuration != 1) {
            lore.add("<7>Your pet fuses its power with placed");
            lore.add("<9>Deployables <7>to give them <a>" + deployableDuration + "x <7>duration.");
        }
        return lore;
    }
}
