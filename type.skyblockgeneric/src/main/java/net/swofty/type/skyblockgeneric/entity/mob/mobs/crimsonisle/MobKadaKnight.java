package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.monster.zombie.ZombifiedPiglinMeta;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

public class MobKadaKnight extends CrimsonIsleMob {
    public MobKadaKnight() {
        super(CrimsonIsleMobDefinitions.KADA_KNIGHT, 8);
    }

    @Override
    public void onSpawn() {
        MobPart rider = new MobPart(EntityType.ZOMBIFIED_PIGLIN, this);
        rider.editEntityMeta(ZombifiedPiglinMeta.class, meta -> meta.setBaby(true));
        stack(rider);
    }
}
