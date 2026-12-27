package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;

import java.util.concurrent.ThreadLocalRandom;

/** Turns up rarely among the outpost's regular mobs. */
public class MobKrondorNecromancer extends CrimsonIsleMob implements MobPlayerSkin {
    /** Checked every 5 seconds while none is alive, so one returns after about 5 minutes. */
    private static final int SPAWN_ODDS = 60;

    public MobKrondorNecromancer() {
        super(CrimsonIsleMobDefinitions.KRONDOR_NECROMANCER, 1);
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return ThreadLocalRandom.current().nextInt(SPAWN_ODDS) == 0;
    }

    @Override
    public String getSkinTexture() {
        return null;
    }

    @Override
    public String getSkinSignature() {
        return null;
    }
}
