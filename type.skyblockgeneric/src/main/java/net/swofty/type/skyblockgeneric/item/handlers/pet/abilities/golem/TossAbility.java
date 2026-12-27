package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.golem;

import net.minestom.server.coordinate.Vec;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.List;

@PetAbilityRegistration(pet = PetHandler.GOLEM, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class TossAbility implements PetAbility {
    private int hits;
    private long lastToss;

    @Override
    public String getName() {
        return "Toss";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Every 5 hits, throw the enemy up into",
                "<7>the air and deal <a>5x <7>damage <8>(5s cooldown)<7>."
        );
    }

    @PetEventHandler
    public void onMeleeDamageDealt(PetEvent.MeleeDamageDealt event) {
        if (++hits < 5 || System.currentTimeMillis() - lastToss < 5000) return;
        hits = 0;
        lastToss = System.currentTimeMillis();
        event.mob().setVelocity(new Vec(0, 15, 0));
        AttackService.applyHit(event.player(), event.mob(), (float) event.damage() * 5, false);
    }
}
