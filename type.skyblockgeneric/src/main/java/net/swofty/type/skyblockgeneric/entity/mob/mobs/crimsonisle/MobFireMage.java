package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;

public class MobFireMage extends CrimsonIsleMob implements MobPlayerSkin {
    public MobFireMage() {
        super(CrimsonIsleMobDefinitions.FIRE_MAGE, 10);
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
