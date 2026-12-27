package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.guardian;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.GUARDIAN, minimumRarity = Rarity.COMMON)
public final class LazerbeamAbility implements PetAbility {
    private static final RarityValue<Double> INTELLIGENCE_MULTIPLIER_PER_LEVEL =
            new RarityValue<>(0.02, 0.06, 0.1, 0.15, 0.2, 1.2, 0.0);
    private static final double RANGE = 10;
    private int pulses;

    @Override
    public String getName() {
        return "Lazerbeam";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String multiplier = decimalify(INTELLIGENCE_MULTIPLIER_PER_LEVEL.getForRarity(rarity) * level, 2);

        return List.of(
                "<7>Zaps your enemies for <b>" + multiplier + "x",
                "<stat:intelligence> <7>every <a>3s<7>."
        );
    }

    @PetEventHandler
    public void onPulse(PetEvent.Pulse event) {
        if (++pulses < 3 || HypixelConst.isIslandServer()) return;
        List<SkyBlockMob> mobs = event.mobsAround(event.player().getPosition(), RANGE);
        if (mobs.isEmpty()) return;
        pulses = 0;
        double intelligence = event.player().getStatistics().allStatistics().getOverall(ItemStatistic.INTELLIGENCE);
        if (intelligence <= 0) return;
        double damage = intelligence * INTELLIGENCE_MULTIPLIER_PER_LEVEL.getForRarity(event.rarity()) * event.level();
        AttackService.applyHit(event.player(), mobs.getFirst(), (float) damage, false);
    }
}
