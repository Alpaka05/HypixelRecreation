package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class ThunderStaticChargeEffect extends ArmorSetEffect {
    private final Map<SkyBlockPlayer, Long> chargingSince = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public String getName() { return "Static Charge"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Gains <red>1</red> static charge every <yellow>" + chargeTime(context) / 1000,
                "seconds.",
                "Hitting a target will cause a",
                "discharge, adding <green>" + Math.round(damagePerCharge(context) * 100) + "%</green> damage to that",
                "hit for each charge collected.",
                "",
                "Maximum Charge Capacity: <red>" + maximumCharges(context) + "</red>"
        );
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType != SetHitType.MELEE) return;
        long now = System.currentTimeMillis();
        int charges = charges(context, now);
        if (charges == 0) return;
        chargingSince.put(context.player(), now);
        AttackService.applyHit(context.player(), mob, (float) (damage * damagePerCharge(context) * charges),
                false, HitType.ENCHANTMENT);
    }

    @Override
    public Text getActionBarDisplay(ArmorSetContext context) {
        int charges = charges(context, System.currentTimeMillis());
        return charges == 0 ? Text.empty() : Text.of("<e>{}", "⚡".repeat(charges));
    }

    private int charges(ArmorSetContext context, long now) {
        long since = chargingSince.computeIfAbsent(context.player(), _ -> now);
        return charges(context, since, now);
    }

    static int charges(ArmorSetContext context, long since, long now) {
        return (int) Math.min(maximumCharges(context), (now - since) / chargeTime(context));
    }

    private static long chargeTime(ArmorSetContext context) {
        return (long) context.tierValue(30_000, 30_000, 25_000, 20_000, 10_000);
    }

    static double damagePerCharge(ArmorSetContext context) {
        return context.tierValue(0.15, 0.15, 0.2, 0.25, 0.4);
    }

    private static int maximumCharges(ArmorSetContext context) {
        return (int) context.tierValue(2, 2, 3, 4, 5);
    }
}
