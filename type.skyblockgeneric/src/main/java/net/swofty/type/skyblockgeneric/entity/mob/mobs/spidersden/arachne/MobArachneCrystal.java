package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

public class MobArachneCrystal extends ArachneBoss {
    public MobArachneCrystal() {
        super(StandardMobDefinitions.ARACHNE_CRYSTAL, MobArachnesBroodCrystal::new, 30);
    }
}
