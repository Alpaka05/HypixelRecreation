package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

public class MobMagmaCube extends CrimsonIsleMob {
    public MobMagmaCube() {
        super(CrimsonIsleMobDefinitions.MAGMA_CUBE, 20);
    }

    @Override
    public void onInit() {
        editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(3));
    }
}
