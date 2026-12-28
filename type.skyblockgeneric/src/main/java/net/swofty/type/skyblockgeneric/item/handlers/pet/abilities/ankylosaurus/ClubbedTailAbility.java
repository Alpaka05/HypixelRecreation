package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.ankylosaurus;

import net.swofty.commons.skyblock.item.Rarity;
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

@PetAbilityRegistration(pet = PetHandler.ANKYLOSAURUS, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class ClubbedTailAbility implements PetAbility {
    private static final int HITS_REQUIRED = 5;
    private static final double AOE_RADIUS = 5;
    private static final RarityValue<Double> DAMAGE_PERCENT_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.5, 0.0, 0.0);

    private int hits;

    @Override
    public String getName() {
        return "Clubbed Tail";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = DAMAGE_PERCENT_PER_LEVEL.getForRarity(rarity) * level;

        return List.of(
                "<7>Every 5th hit deals <a>" + decimalify(value, 1) + "% <7>of your",
                "<7>final damage to enemies within 5",
                "<7>blocks. Enemies hit deal 10% less",
                "<7>damage for 10s."
        );
    }

    @PetEventHandler
    public void onMeleeDamageDealt(PetEvent.MeleeDamageDealt event) {
        if (++hits < HITS_REQUIRED) return;
        hits = 0;
        float damage = (float) (event.damage() * DAMAGE_PERCENT_PER_LEVEL.getForRarity(event.rarity()) * event.level() / 100);
        for (SkyBlockMob mob : event.mobsAround(event.mob().getPosition(), AOE_RADIUS)) {
            if (mob == event.mob()) continue;
            AttackService.applyHit(event.player(), mob, damage, false);
            mob.reduceDamage(10, 10_000);
        }
    }
}
