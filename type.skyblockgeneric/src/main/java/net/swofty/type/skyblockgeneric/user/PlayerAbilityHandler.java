package net.swofty.type.skyblockgeneric.user;

import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;

import java.util.HashMap;
import java.util.Map;

public class PlayerAbilityHandler {
    private final SkyBlockPlayer player;
    private final Map<String, Long> abilityCooldowns = new HashMap<>();

    public PlayerAbilityHandler(SkyBlockPlayer player) {
        this.player = player;
    }

    public boolean canUseAbility(SkyBlockItem item, RegisteredAbility ability) {
        Long lastUsedTime = abilityCooldowns.get(cooldownKey(item, ability));

        long cooldownDurationMillis = (long) effectiveCooldown(item, ability.getCooldownTicks());
        return lastUsedTime == null || (System.currentTimeMillis() - lastUsedTime) >= cooldownDurationMillis;
    }

    public long getRemainingCooldown(SkyBlockItem item, RegisteredAbility ability) {
        Long lastUsedTime = abilityCooldowns.get(cooldownKey(item, ability));
        long cooldownDurationMillis = (long) effectiveCooldown(item, ability.getCooldownTicks());
        if (lastUsedTime == null) {
            return 0;
        }
        long timePassed = System.currentTimeMillis() - lastUsedTime;
        return timePassed < cooldownDurationMillis ? cooldownDurationMillis - timePassed : 0;
    }

    public void startAbilityCooldown(SkyBlockItem item, RegisteredAbility ability) {
        abilityCooldowns.put(cooldownKey(item, ability), System.currentTimeMillis());
    }

    private static String cooldownKey(SkyBlockItem item, RegisteredAbility ability) {
        return item.getAttributeHandler().getTypeAsString() + ":" + ability.getId();
    }

    private double effectiveCooldown(SkyBlockItem item, int coolDownDurationTicks) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        PetEvent.AbilityCooldown event = player.getPetData()
                .dispatch(new PetEvent.AbilityCooldown(player, pet, item, coolDownDurationTicks * 50D));
        return event.cooldown();
    }
}
