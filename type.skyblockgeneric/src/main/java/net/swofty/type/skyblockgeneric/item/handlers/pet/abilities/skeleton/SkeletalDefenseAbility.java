package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.skeleton;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.List;

@PetAbilityRegistration(pet = PetHandler.SKELETON, minimumRarity = Rarity.LEGENDARY)
public final class SkeletalDefenseAbility implements PetAbility {
    private static final double RANGE = 5;
    private long lastShot;

    @Override
    public String getName() {
        return "Skeletal Defense";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Your skeleton shoots an arrow dealing",
                "<a>30x <7>your <stat:crit_damage> <7>when a mob gets",
                "<7>close to you (<a>5s <7>cooldown)."
        );
    }

    @PetEventHandler
    public void onPulse(PetEvent.Pulse event) {
        if (System.currentTimeMillis() - lastShot < 5000) return;
        List<SkyBlockMob> mobs = event.mobsAround(event.player().getPosition(), RANGE);
        if (mobs.isEmpty()) return;
        lastShot = System.currentTimeMillis();
        double critDamage = event.player().getStatistics().allStatistics().getOverall(ItemStatistic.CRITICAL_DAMAGE);
        AttackService.applyHit(event.player(), mobs.getFirst(), (float) (critDamage * 30), false);
    }
}
