package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.List;

public final class CactusDeflectEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Deflect"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Rebound <a>33% <7>of the damage you take",
                "back at your enemy.");
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        if (damage > 0) AttackService.applyHit(context.player(), mob, damage * 0.33F, false);
        return damage;
    }
}
