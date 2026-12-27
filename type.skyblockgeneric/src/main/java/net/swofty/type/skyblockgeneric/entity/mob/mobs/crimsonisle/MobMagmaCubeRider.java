package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

public class MobMagmaCubeRider extends CrimsonIsleMob {
    public MobMagmaCubeRider() {
        super(CrimsonIsleMobDefinitions.MAGMA_CUBE_RIDER, 12);
    }

    @Override
    public void onInit() {
        editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(3));
    }

    @Override
    public void onSpawn() {
        stack(new MobPart(EntityType.ZOMBIFIED_PIGLIN, this));
    }
}
