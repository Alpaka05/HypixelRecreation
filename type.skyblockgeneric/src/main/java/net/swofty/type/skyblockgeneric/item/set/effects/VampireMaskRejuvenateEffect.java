package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.List;

public final class VampireMaskRejuvenateEffect extends ArmorSetEffect {
    private static final double RADIUS = 8;
    private static final float DRAIN = 5;

    @Override
    public String getName() { return "Rejuvenate"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("While wearing, drains <a>5 <7>health per",
                "second from all monsters within <a>8",
                "blocks.");
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        float drained = 0;
        for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), RADIUS)) {
            if (AttackService.applyMagicHit(player, mob, DRAIN)) drained += DRAIN;
        }
        if (drained > 0) player.heal(drained);
    }
}
