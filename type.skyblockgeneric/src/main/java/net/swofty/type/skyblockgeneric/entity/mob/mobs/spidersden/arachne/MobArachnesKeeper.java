package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

public class MobArachnesKeeper extends ArachneSpider {
    private static final long RESPAWN_MS = 60_000;
    private static volatile long slainAt;

    public MobArachnesKeeper() {
        super(StandardMobDefinitions.ARACHNES_KEEPER);
    }

    @Override
    protected boolean isImmuneTo(Damage damage) {
        return super.isImmuneTo(damage) || damage.getType().equals(DamageType.ARROW);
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
