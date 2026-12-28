package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

abstract class BiteProofEffect extends ArmorSetEffect {
    private final int percent;

    protected BiteProofEffect(int percent) {
        this.percent = percent;
    }

    @Override
    public String getName() { return "Bite Proof"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("<8>• <7>Receive <a>-" + percent + "% <7>damage from <a>☮ Animal <7>mobs.");
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return mob.getMobTypes().contains(MobType.ANIMAL) ? damage * (1 - percent / 100F) : damage;
    }
}
