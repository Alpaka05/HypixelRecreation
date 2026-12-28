package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

import java.util.List;

public class MobArachnesBrood extends ArachneSpider {
    public MobArachnesBrood() {
        super(StandardMobDefinitions.ARACHNES_BROOD);
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of();
    }
}
