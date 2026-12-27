package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.metadata.EntityMeta;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

public class MobFlamingSpider extends CrimsonIsleMob {
    public MobFlamingSpider() {
        super(CrimsonIsleMobDefinitions.FLAMING_SPIDER, 16);
    }

    @Override
    public void onInit() {
        editEntityMeta(EntityMeta.class, meta -> meta.setOnFire(true));
    }
}
