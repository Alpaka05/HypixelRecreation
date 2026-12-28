package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.impl.StackingArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class HollowSpiritEffect extends StackingArmorSetEffect {
    private static final int[] MAXIMUM_STACKS = {10, 15, 20, 30, 40};
    private static final double SUPPORT_RANGE = 25;
    private static final int MAXIMUM_SUPPORTERS = 4;

    private final Map<SkyBlockPlayer, Map<UUID, Long>> lastGains = Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public String getName() { return "Spirit"; }

    @Override
    protected String getSymbol() { return "⚶"; }

    /** The cooldown of Spirit applies to each attacking player separately, see {@link #gainFrom}. */
    @Override
    protected long getGainCooldown(ArmorSetContext context) { return 0; }

    @Override
    public int getMaximumStacks(ArmorSetContext context) {
        return MAXIMUM_STACKS[context.lowestTier().ordinal()];
    }

    private static long getAttackerCooldown(ArmorSetContext context) {
        return (long) context.tierValue(3000, 3000, 2000, 1000);
    }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Every <green>" + getAttackerCooldown(context) / 1000 + "s</green>, up to <green>5</green> nearby player's attacks",
                "grant <red>1</red> stack of <gold>⚶ Spirit</gold>. (Max <red>" + getMaximumStacks(context) + "</red> Stacks)",
                "Lose <red>1</red> after <red>" + getDrainTime(context) / 1000 + "s</red> of not gaining a stack.",
                "",
                "Stacks can be used with a <gold>Hollow Wand</gold> to cast",
                "spells."
        );
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        gainFrom(context, context.player());
    }

    /** Lets an attack of {@code attacker} charge everybody nearby who wears the set. */
    public static void supportNearbyWearers(SkyBlockPlayer attacker) {
        if (attacker.getInstance() == null) return;
        for (var nearby : attacker.getInstance().getPlayers()) {
            if (nearby == attacker || !(nearby instanceof SkyBlockPlayer wearer)
                    || wearer.getPosition().distanceSquared(attacker.getPosition()) > SUPPORT_RANGE * SUPPORT_RANGE) continue;
            ArmorSetContext context = ArmorSetContext.of(ArmorSetRegistry.HOLLOW, wearer);
            HollowSpiritEffect spirit = instance();
            if (spirit.isActive(context)) spirit.gainFrom(context, attacker);
        }
    }

    public static HollowSpiritEffect instance() {
        return (HollowSpiritEffect) ArmorSetRegistry.HOLLOW.getEffects().getFirst();
    }

    private void gainFrom(ArmorSetContext context, SkyBlockPlayer attacker) {
        Map<UUID, Long> gains = lastGains.computeIfAbsent(context.player(), _ -> new HashMap<>());
        synchronized (gains) {
            if (!canGainFrom(gains, context.player().getUuid(), attacker.getUuid(),
                    System.currentTimeMillis(), getAttackerCooldown(context))) return;
            gains.put(attacker.getUuid(), System.currentTimeMillis());
        }
        gainStack(context);
    }

    static boolean canGainFrom(Map<UUID, Long> gains, UUID wearer, UUID attacker, long now, long cooldown) {
        gains.values().removeIf(lastGain -> now - lastGain >= cooldown);
        if (gains.containsKey(attacker)) return false;
        return attacker.equals(wearer)
                || gains.keySet().stream().filter(source -> !source.equals(wearer)).count() < MAXIMUM_SUPPORTERS;
    }
}
