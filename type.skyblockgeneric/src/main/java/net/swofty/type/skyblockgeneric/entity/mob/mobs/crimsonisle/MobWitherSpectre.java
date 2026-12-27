package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.metadata.monster.CreeperMeta;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

public class MobWitherSpectre extends CrimsonIsleMob {
    public MobWitherSpectre() {
        super(CrimsonIsleMobDefinitions.WITHER_SPECTRE, 8);
    }

    @Override
    public void onInit() {
        setInvisible(true);
        editEntityMeta(CreeperMeta.class, meta -> meta.setCharged(true));
    }

    @Override
    public void attack(Entity target, boolean swingHand) {
        super.attack(target, swingHand);
        wither(target, 5 * 20);
    }
}
