package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.grandma_wolf;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static net.swofty.commons.StringUtility.commaify;

@PetAbilityRegistration(pet = PetHandler.GRANDMA_WOLF, minimumRarity = Rarity.COMMON)
public final class KillComboAbility implements PetAbility {
    private int stacks;
    private long lastProc;
    private long effectGeneration;

    private static final RarityValue<Integer> COMBAT_WISDOM = new RarityValue<>(2, 2, 3, 4, 5, 5, 0);

    private static final RarityValue<Integer> COINS = new RarityValue<>(2, 4, 6, 8, 10, 10, 0);


    private static final double[] BASE_DURATIONS = {8.00, 6.00, 4.00, 3.00, 3.00, 2.00};
    private static final double[] DURATION_PER_LEVEL = {0.02, 0.02, 0.02, 0.02, 0.01, 0.01};
    private static final int[] THRESHOLDS = {5, 10, 15, 20, 25, 30};

    @Override
    public String getName() {
        return "Kill Combo";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String d5 = commaify(BASE_DURATIONS[0] + level * DURATION_PER_LEVEL[0]);
        String d10 = commaify(BASE_DURATIONS[1] + level * DURATION_PER_LEVEL[1]);
        String d15 = commaify(BASE_DURATIONS[2] + level * DURATION_PER_LEVEL[2]);
        String d20 = commaify(BASE_DURATIONS[3] + level * DURATION_PER_LEVEL[3]);
        String d25 = commaify(BASE_DURATIONS[4] + level * DURATION_PER_LEVEL[4]);
        String d30 = commaify(BASE_DURATIONS[5] + level * DURATION_PER_LEVEL[5]);

        int coins = COINS.getForRarity(rarity);
        int wisdom = COMBAT_WISDOM.getForRarity(rarity);

        return Arrays.asList(
                "<7>Gain buffs for combo kills. Effects",
                "<7>stack as you increase your combo.",
                "",
                "<a>5 Combo <8>(lasts <a>" + d5 + "<8>s)",
                " <stat:combat_wisdom:+" + wisdom + ">",
                "<a>10 Combo <8>(lasts " + d10 + "s)",
                " <8>+<6>" + coins + " <7>coins per kill",
                "<a>15 Combo <8>(lasts " + d15 + "s)",
                " <stat:combat_wisdom:+" + wisdom + ">",
                "<a>20 Combo <8>(lasts " + d20 + "s)",
                " <8>+<6>" + coins + " <7>coins per kill",
                "<a>25 Combo <8>(lasts " + d25 + "s)",
                " <stat:combat_wisdom:+" + wisdom + ">",
                "<a>30 Combo <8>(lasts " + d30 + "s)",
                " <8>+<6>" + coins + " <7>coins per kill"
        );
    }

    /** The current combo of the player's Grandma Wolf, 0 without one. */
    public static int combo(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || pet.getAttributeHandler().getPotentialType() != ItemType.GRANDMA_WOLF_PET) return 0;
        Rarity rarity = pet.getAttributeHandler().getRarity();
        int level = pet.getAttributeHandler().getPetData().getAsLevel(rarity);
        return player.getPetData().getAbilities(pet).stream()
                .filter(KillComboAbility.class::isInstance).map(KillComboAbility.class::cast)
                .filter(ability -> System.currentTimeMillis() - ability.lastProc
                        <= ability.activeDuration(rarity, level, ability.stacks))
                .mapToInt(ability -> ability.stacks).findFirst().orElse(0);
    }

    private long activeDuration(Rarity rarity, int level, int stacks) {
        double activeDuration = 0;
        for (int i = 0; i < THRESHOLDS.length; i++) {
            if (stacks >= THRESHOLDS[i]) {
                activeDuration = BASE_DURATIONS[i] + level * DURATION_PER_LEVEL[i];
            }
        }
        return (long) (activeDuration * 1000);
    }

    @PetEventHandler
    public void onKillEvent(PetEvent.KilledMob kill) {
        var sourcePet = kill.pet();
        Rarity rarity = sourcePet.getAttributeHandler().getRarity();
        int level = sourcePet.getAttributeHandler().getPetData().getAsLevel(rarity);
        long now = System.currentTimeMillis();
        if (stacks > 0 && now - lastProc > activeDuration(rarity, level, stacks)) stacks = 0;

        stacks++;
        lastProc = now;
        long coinTiers = IntStream.of(10, 20, 30).filter(threshold -> stacks >= threshold).count();
        if (coinTiers > 0) kill.player().addCoins(coinTiers * COINS.getForRarity(rarity));
        long wisdomTiers = IntStream.of(5, 15, 25).filter(threshold -> stacks >= threshold).count();

        ItemStatistics snapshot = ItemStatistics.builder()
                .withBase(ItemStatistic.COMBAT_WISDOM, (double) wisdomTiers * COMBAT_WISDOM.getForRarity(rarity))
                .build();
        long generation = ++effectGeneration;
        long expiresAt = now + activeDuration(rarity, level, stacks);

        kill.player().getStatistics().boostStatistic(
                TemporaryConditionalStatistic.builder()
                        .withStatistics(player -> snapshot)
                        .withExpiry(player -> player.getPetData().isActive(sourcePet)
                                && effectGeneration == generation
                                && System.currentTimeMillis() < expiresAt)
                        .build()
        );
    }
}
