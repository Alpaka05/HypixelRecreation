package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

public class MobArachne extends ArachneBoss {
    public MobArachne() {
        super(StandardMobDefinitions.ARACHNE, MobArachnesBrood::new, 8);
    }
}
