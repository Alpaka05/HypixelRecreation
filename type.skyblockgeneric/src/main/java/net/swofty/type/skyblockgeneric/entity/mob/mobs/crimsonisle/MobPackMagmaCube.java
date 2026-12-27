package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

/** The first hit sometimes turns it into two. */
public class MobPackMagmaCube extends CrimsonIsleMob {
    private static final double SPLIT_CHANCE = 0.5;

    private boolean splitDecided;

    public MobPackMagmaCube() {
        super(CrimsonIsleMobDefinitions.PACK_MAGMA_CUBE, 10);
    }

    @Override
    public void onInit() {
        editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(2));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        boolean damaged = super.damage(damage);
        if (damaged && !splitDecided) {
            splitDecided = true;
            if (!isDead() && ThreadLocalRandom.current().nextDouble() < SPLIT_CHANCE) split();
        }
        return damaged;
    }

    private void split() {
        MobPackMagmaCube twin = new MobPackMagmaCube();
        twin.splitDecided = true;
        twin.setInstance(getInstance(), getPosition().add(0.5, 0, 0.5));
    }
}
