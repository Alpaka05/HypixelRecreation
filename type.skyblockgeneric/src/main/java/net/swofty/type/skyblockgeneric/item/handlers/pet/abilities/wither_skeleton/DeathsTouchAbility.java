package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wither_skeleton;

import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.WITHER_SKELETON, minimumRarity = Rarity.LEGENDARY)
public final class DeathsTouchAbility implements PetAbility {
    private static final double PER_LEVEL = 2.0;
    private static final int SECONDS = 3;
    private final Map<SkyBlockMob, Long> withered = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public String getName() {
        return "Death's Touch";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL * level;

        return List.of(
                "<7>Upon hitting an enemy inflict",
                "<7>the wither effect for <a>" + decimalify(value, 1) + "%<7>",
                "<7>damage over 3 seconds. <8>Does not stack"
        );
    }

    @PetEventHandler
    public void onDamageDealt(PetEvent.DamageDealt event) {
        SkyBlockMob mob = event.mob();
        long now = System.currentTimeMillis();
        if (withered.getOrDefault(mob, 0L) > now) return;
        withered.put(mob, now + SECONDS * 1000L);
        float damage = (float) (event.damage() * PER_LEVEL * event.level() / 100 / SECONDS);
        for (int second = 1; second <= SECONDS; second++) {
            mob.scheduler().buildTask(() -> AttackService.applyHit(event.player(), mob, damage, false))
                    .delay(TaskSchedule.seconds(second)).schedule();
        }
    }
}
