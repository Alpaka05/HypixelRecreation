package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

import java.util.List;

public class MobArachnesBroodCrystal extends ArachneSpider {
    public MobArachnesBroodCrystal() {
        super(StandardMobDefinitions.ARACHNES_BROOD_CRYSTAL);
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of();
    }
}
