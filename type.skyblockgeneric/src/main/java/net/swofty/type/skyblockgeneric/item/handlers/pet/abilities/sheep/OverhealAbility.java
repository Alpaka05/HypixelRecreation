package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.sheep;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.SHEEP, minimumRarity = Rarity.RARE)
public final class OverhealAbility implements PetAbility {
    private static final RarityValue<Double> SHIELD_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.1, 0.1, 0.1, 0.0, 0.0);
    private volatile long lastDamage = System.currentTimeMillis();
    private volatile boolean shielded;

    @Override
    public String getName() {
        return "Overheal";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String shield = decimalify(SHIELD_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>Gives a <a>" + shield + "% <7>shield after",
                "<7>not taking damage for 10s."
        );
    }

    @PetEventHandler
    public void onDamaged(PetEvent.Damaged event) {
        lastDamage = System.currentTimeMillis();
        shielded = false;
    }

    @PetEventHandler
    public void onPulse(PetEvent.Pulse event) {
        if (shielded || System.currentTimeMillis() - lastDamage < 10_000) return;
        shielded = true;
        float shield = (float) (event.player().getMaxHealth() * SHIELD_PER_LEVEL.getForRarity(event.rarity()) * event.level() / 100);
        if (event.player().getAdditionalHearts() < shield) event.player().setAdditionalHearts(shield);
    }
}
