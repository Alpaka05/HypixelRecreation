package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.List;

public final class WolfhoundBeastSwipeEffect extends ArmorSetEffect {
    private static final double LENGTH = 5;
    private static final double ANGLE = 120;

    @Override
    public String getName() { return "Beast Swipe"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("While sneaking, your melee attacks create",
                "large sweeping strikes inheriting all stats and",
                "upgrades of held sword.");
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        SkyBlockPlayer player = context.player();
        if (hitType != SetHitType.MELEE || !player.isSneaking()) return;
        for (SkyBlockMob other : AbilityDamage.mobsInCone(player, LENGTH, ANGLE)) {
            if (other != mob) AttackService.applyHit(player, other, damage, false, HitType.MELEE);
        }
    }
}
