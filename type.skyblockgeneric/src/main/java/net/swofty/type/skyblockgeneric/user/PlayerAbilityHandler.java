package net.swofty.type.skyblockgeneric.user;

import lombok.Getter;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.block.BlockFace;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.upgrade.PowerScrolls;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerAbilityHandler {
    private static final int VISIBLE_COOLDOWN_TICKS = 20;

    private final SkyBlockPlayer player;
    private final Map<String, Long> abilityCooldowns = new ConcurrentHashMap<>();
    private final Map<String, Buff> buffs = new ConcurrentHashMap<>();
    private volatile long disabledUntil;
    /** The item whose ability is being cast right now. */
    @Getter
    private @Nullable SkyBlockItem castItem;

    public PlayerAbilityHandler(SkyBlockPlayer player) {
        this.player = player;
    }

    public void disableAbilities(long millis) {
        disabledUntil = Math.max(disabledUntil, System.currentTimeMillis() + millis);
    }

    public boolean areAbilitiesDisabled() {
        return System.currentTimeMillis() < disabledUntil;
    }

    public void cast(SkyBlockItem item, RegisteredAbility ability, @Nullable Point targetedBlock, @Nullable BlockFace blockFace) {
        castItem = item;
        try {
            castHeld(item, ability, targetedBlock, blockFace);
        } finally {
            castItem = null;
        }
    }

    private void castHeld(SkyBlockItem item, RegisteredAbility ability, @Nullable Point targetedBlock, @Nullable BlockFace blockFace) {
        if (item.hasComponent(ItemRequirementsComponent.class)
                && !item.getComponent(ItemRequirementsComponent.class).ensureCanUse(player)) return;
        if (ability.recast(player)) return;
        if (!ability.getCost().canUse(player)) {
            ability.getCost().onFail(player);
            return;
        }

        long remainingCooldown = getRemainingCooldown(item, ability);
        if (remainingCooldown > 0) {
            if (ability.getCooldownTicks() >= VISIBLE_COOLDOWN_TICKS) {
                player.sendMessage("<c>This ability is on cooldown for {}s.", (long) Math.ceil(remainingCooldown / 1000D));
            }
            return;
        }

        if (ability.execute(player, item, targetedBlock, blockFace)) {
            abilityCooldowns.put(cooldownKey(item.getAttributeHandler().getTypeAsString(), ability.getId()), System.currentTimeMillis());
            if (ability.getActivation() == RegisteredAbility.AbilityActivation.RIGHT_CLICK) PowerScrolls.trigger(player, item);
        }
    }

    public long getRemainingCooldown(SkyBlockItem item, RegisteredAbility ability) {
        Long lastUsedTime = abilityCooldowns.get(cooldownKey(item.getAttributeHandler().getTypeAsString(), ability.getId()));
        if (lastUsedTime == null) return 0;
        long passed = System.currentTimeMillis() - lastUsedTime;
        return Math.max(0, (long) effectiveCooldown(item, ability.getCooldownTicks()) - passed);
    }

    public void setBuff(String id, double value, long durationMs) {
        buffs.put(id, new Buff(value, System.currentTimeMillis() + durationMs));
    }

    /** The value of an active buff, or 0 once it has run out. */
    public double getBuff(String id) {
        Buff buff = buffs.get(id);
        if (buff == null) return 0;
        if (System.currentTimeMillis() < buff.expiration()) return buff.value();
        buffs.remove(id, buff);
        return 0;
    }

    public void removeBuff(String id) {
        buffs.remove(id);
    }

    public void resetCooldown(ItemType item, String abilityId) {
        abilityCooldowns.remove(cooldownKey(item.name(), abilityId));
    }

    /** Starts the cooldown as if the ability had been used {@code passedMs} ago. */
    public void startCooldown(ItemType item, String abilityId, long passedMs) {
        abilityCooldowns.put(cooldownKey(item.name(), abilityId), System.currentTimeMillis() - passedMs);
    }

    private static String cooldownKey(String item, String abilityId) {
        return item + ":" + abilityId;
    }

    private double effectiveCooldown(SkyBlockItem item, int coolDownDurationTicks) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        PetEvent.AbilityCooldown event = player.getPetData()
                .dispatch(new PetEvent.AbilityCooldown(player, pet, item, coolDownDurationTicks * 50D));
        return event.cooldown();
    }

    private record Buff(double value, long expiration) {
    }
}
