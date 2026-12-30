package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.mithril_golem;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.MITHRIL_GOLEM, minimumRarity = Rarity.MYTHIC)
public final class GhostBusterAbility implements PetAbility {
    private static final double CHANCE_PER_LEVEL = 0.05;
    private static final int MIN_POWDER = 50;
    private static final int MAX_POWDER = 5_000;

    @Override
    public String getName() {
        return "Ghost Buster";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Killing a <c>Ghost <7>has a <a>" + decimalify(CHANCE_PER_LEVEL * level, 2) + "% <7>chance to",
                "<7>drop some <2>Mithril Powder<7>."
        );
    }

    @PetEventHandler
    public void onKill(PetEvent.KilledMob kill) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (!kill.mob().getDisplayName().equals("Ghost") || random.nextDouble(100) >= CHANCE_PER_LEVEL * kill.level()) return;
        HotmService.addPowder(kill.player(), TreePowder.MITHRIL, random.nextInt(MIN_POWDER, MAX_POWDER + 1), false);
    }
}
