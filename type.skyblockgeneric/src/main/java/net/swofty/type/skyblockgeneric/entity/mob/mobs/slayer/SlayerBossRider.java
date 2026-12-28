package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/** A body part riding a slayer boss, such as the Broodfather's cave spider. Hitting it hits the boss. */
@Getter
@Setter
public final class SlayerBossRider extends LivingEntity {
    private @Nullable SlayerBossMob boss;

    public SlayerBossRider(EntityType entityType) {
        super(entityType);
        setInvulnerable(true);
    }

    /** The boss for one of its riders, any other entity unchanged. */
    public static Entity resolve(Entity target) {
        return target instanceof SlayerBossRider rider && rider.boss != null ? rider.boss : target;
    }
}
