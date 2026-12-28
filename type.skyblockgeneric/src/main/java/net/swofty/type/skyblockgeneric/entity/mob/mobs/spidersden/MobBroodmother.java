package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden;

import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

public class MobBroodmother extends ProfiledBestiaryMob {
    private static final long RESPAWN_MS = 150_000;
    private static volatile long slainAt;

    public MobBroodmother() {
        super(StandardMobDefinitions.BROODMOTHER);
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return System.currentTimeMillis() - slainAt >= RESPAWN_MS;
    }

    @Override
    public void kill() {
        slainAt = System.currentTimeMillis();
        super.kill();
    }
}
