package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;

import java.util.ArrayList;
import java.util.List;

/** A Crimson Isle mob that keeps {@code spawnAmount} of itself alive in its home region. */
public abstract class CrimsonIsleMob extends ProfiledBestiaryMob {
    private final int spawnAmount;
    private final List<MobPart> parts = new ArrayList<>();

    protected CrimsonIsleMob(MobDefinition definition, int spawnAmount) {
        super(definition);
        this.spawnAmount = spawnAmount;
    }

    @Override
    public List<Populator> getPopulators() {
        return definition.targetRegion() == null ? List.of()
                : List.of(new Populator(definition.targetRegion(), spawnAmount));
    }

    /** Seats the parts on top of this mob, bottom to top, and moves the name tag above the last one. */
    protected void stack(MobPart... bodies) {
        Entity top = this;
        for (MobPart part : bodies) {
            top.addPassenger(part);
            parts.add(part);
            top = part;
        }
        for (Entity passenger : List.copyOf(getPassengers())) {
            if (passenger instanceof NameTagStand nameTag) {
                removePassenger(nameTag);
                top.addPassenger(nameTag);
            }
        }
    }

    protected static void wither(Entity target, int ticks) {
        if (target instanceof LivingEntity) target.addEffect(new Potion(PotionEffect.WITHER, (byte) 0, ticks));
    }

    @Override
    public void kill() {
        super.kill();
        removeParts();
    }

    @Override
    public void remove() {
        removeParts();
        super.remove();
    }

    private void removeParts() {
        parts.forEach(Entity::remove);
        parts.clear();
    }
}
