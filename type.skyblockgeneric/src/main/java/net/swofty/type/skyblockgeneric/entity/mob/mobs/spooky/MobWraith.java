package net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky;

import net.swofty.type.skyblockgeneric.entity.mob.impl.SpookyMobDefinitions;

public class MobWraith extends SpookyFestivalMob {
    public MobWraith() {
        super(SpookyMobDefinitions.WRAITH);
        setInvisible(true);
        wearHead();
    }
}
