package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.slayer.gear.Venom;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public abstract class OctodexterityEffect extends ArmorSetEffect {
    private final Map<UUID, Integer> strikes = new ConcurrentHashMap<>();
    private final int strikesNeeded;

    protected OctodexterityEffect(int strikesNeeded) {
        this.strikesNeeded = strikesNeeded;
    }

    @Override
    public String getName() { return "Octodexterity"; }

    protected abstract double damageBonus(int wornPieces);

    protected abstract double healingReduction(int wornPieces);

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return isCharged(context) ? (float) (damage * (1 + damageBonus(context.wornPieces()))) : damage;
    }

    @Override
    public void onMeleeHit(ArmorSetContext context, SkyBlockMob mob) {
        if (isCharged(context)) Venom.apply(mob, healingReduction(context.wornPieces()));
        strikes.merge(context.player().getUuid(), 1, (landed, one) -> (landed + one) % strikesNeeded);
    }

    private boolean isCharged(ArmorSetContext context) {
        return context.player() != null
                && strikes.getOrDefault(context.player().getUuid(), 0) == strikesNeeded - 1;
    }
}
