package net.swofty.type.skyblockgeneric.entity.mob;

import lombok.Getter;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;

/** A further body riding on a mob (a rider, a stacked blaze). Hits on it land on the mob it belongs to. */
@Getter
public class MobPart extends LivingEntity {
    private final SkyBlockMob owner;

    public MobPart(EntityType type, SkyBlockMob owner) {
        super(type);
        this.owner = owner;
    }

    public static Entity resolve(Entity target) {
        return target instanceof MobPart part ? part.getOwner() : target;
    }
}
