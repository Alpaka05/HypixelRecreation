package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability;

import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;

import java.util.concurrent.atomic.AtomicInteger;

public final class MagmaSlugAbility implements SeaCreatureAbility {
    private static final int BABIES = 3;

    @Override
    public void onKilled(SeaCreatureMob mob) {
        AtomicInteger alive = new AtomicInteger(BABIES);
        for (int i = 0; i < BABIES; i++) {
            SeaCreatureSpawner.summon(mob, LavaSeaCreatureProfiles.babyMagmaSlug(alive), mob.getPosition());
        }
    }

    public static final class Baby implements SeaCreatureAbility {
        private final AtomicInteger alive;
        private boolean last;

        public Baby(AtomicInteger alive) {
            this.alive = alive;
        }

        @Override
        public void onKilled(SeaCreatureMob mob) {
            last = alive.decrementAndGet() == 0;
        }

        @Override
        public boolean dropsLoot() {
            return last;
        }
    }
}
