package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.zombie;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.ZOMBIE, minimumRarity = Rarity.LEGENDARY)
public final class LivingDeadAbility implements PetAbility {
    private static final double PER_LEVEL = 0.25;
    private static final List<String> UNDEAD_ARMOR = List.of("REAPER_", "REVENANT_", "ROTTEN_", "SKELETON_GRUNT_",
            "SKELETON_SOLDIER_", "SKELETON_MASTER_", "SKELETON_LORD_", "SKELETOR_", "ZOMBIE_SOLDIER_", "ZOMBIE_KNIGHT_",
            "ZOMBIE_COMMANDER_", "ZOMBIE_LORD_", "ZOMBIE_HEART", "CRYSTALLIZED_HEART", "REVIVED_HEART");

    @Override
    public String getName() {
        return "Living Dead";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL * level;

        return List.of(
                "<7>Increases all stats on",
                "<2>Undead <7>armor by <a>" + decimalify(value, 1) + "%<7>."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, Rarity rarity, int level) {
        return ItemStatistics.multiply(player.getStatistics().wornArmorStatistics(
                type -> UNDEAD_ARMOR.stream().anyMatch(type.name()::startsWith)), PER_LEVEL * level / 100);
    }
}
