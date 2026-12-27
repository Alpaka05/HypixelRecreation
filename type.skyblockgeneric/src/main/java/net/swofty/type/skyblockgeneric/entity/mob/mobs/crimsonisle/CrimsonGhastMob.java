package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FlyingStrollGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;

/** The Wasteland's ghasts: in the sky from 7 PM to 6 AM SkyBlock time, gone by day. */
public abstract class CrimsonGhastMob extends CrimsonIsleMob {
    protected static final int SIGHT = 32;
    private static final int MAX_LIFT = 25;

    protected CrimsonGhastMob(MobDefinition definition, int spawnAmount) {
        super(definition, spawnAmount);
    }

    static boolean isGhastHour(int hour) {
        return hour >= 19 || hour < 6;
    }

    protected FlyingStrollGoal drift() {
        return new FlyingStrollGoal(this, 16, 0.12, definition.targetRegion());
    }

    @Override
    public void onInit() {
        setNoGravity(true);
    }

    @Override
    public void onSpawn() {
        Pos sky = getPosition();
        for (int lift = 0; lift < MAX_LIFT; lift++) {
            Pos higher = sky.add(0, 1, 0);
            SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(higher);
            if (region == null || region.getType() != definition.targetRegion()
                    || !FlyingStrollGoal.hasRoom(getInstance(), higher, getBoundingBox())) break;
            sky = higher;
        }
        teleport(sky);
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return isGhastHour(SkyBlockCalendar.getHour());
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (getAliveTicks() % 100 == 99 && !isDead() && !isGhastHour(SkyBlockCalendar.getHour())) despawnQuietly();
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
    }
}
