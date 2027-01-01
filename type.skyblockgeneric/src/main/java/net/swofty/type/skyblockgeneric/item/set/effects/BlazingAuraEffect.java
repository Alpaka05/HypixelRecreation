package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.blaze.BlingArmorAbility;
import net.minestom.server.entity.attribute.Attribute;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.ArrayList;
import java.util.List;

abstract class BlazingAuraEffect extends ArmorSetEffect {
    static final double RADIUS = 5;
    private static final double HEALTH_SHARE = 0.03;
    private static final int BASE_CAP = 500;
    private static final int CAP_PER_STEP = 100;
    private static final int RODS_PER_STEP = 5_000;
    private static final int MAXIMUM_CAP = 5_000;

    private final double baseDamage;

    protected BlazingAuraEffect(double baseDamage) {
        this.baseDamage = baseDamage;
    }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    protected abstract List<String> describeAura();

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        int rods = context.player() == null ? 0 : context.player().getCollection().get(ItemType.BLAZE_ROD);
        List<String> lines = new ArrayList<>(describeAura());
        lines.add("<7>Max <c>" + StringUtility.commaify(damageCap(rods)) + " <7>damage/s");
        lines.add("<7>Blaze Rod Collection: <6>" + StringUtility.commaify(rods));
        lines.add("<8>+100 per 5,000 rods");
        return lines;
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        int cap = damageCap(player.getCollection().get(ItemType.BLAZE_ROD));
        double multiplier = BlingArmorAbility.auraMultiplier(player);
        for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), RADIUS)) {
            double damage = baseDamage + mob.getAttributeValue(Attribute.MAX_HEALTH) * HEALTH_SHARE;
            AttackService.applyMagicHit(player, mob, (float) (Math.min(cap, damage) * multiplier));
            affect(mob);
        }
    }

    protected void affect(SkyBlockMob mob) {
    }

    static int damageCap(int rods) {
        return Math.min(MAXIMUM_CAP, BASE_CAP + rods / RODS_PER_STEP * CAP_PER_STEP);
    }
}
