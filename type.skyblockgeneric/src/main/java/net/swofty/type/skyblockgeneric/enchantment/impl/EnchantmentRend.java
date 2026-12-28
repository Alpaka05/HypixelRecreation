package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EnchantmentRend extends UltimateEnchantment {
    private static final Tag<Map<UUID, Quills>> QUILLS = Tag.Transient("rend_quills");
    private static final String COOLDOWN = "REND_COOLDOWN";
    private static final long COOLDOWN_MS = 2_000;
    private static final double DAMAGE_PER_LEVEL = 0.05;
    private static final int MAX_ARROWS = 5;
    // Hypixel only says "nearby"; this is the reach of Swarm.
    private static final double RADIUS = 10;

    private record Quills(int arrows, double lastCriticalDamage) {
    }

    public EnchantmentRend() {
        super(32, LOWER_COSTS, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Use Left Click ability to rip your arrows out of nearby enemies. Each arrow deals <c>"
                + Math.round(DAMAGE_PER_LEVEL * level * 100)
                + "% <7>of your last critical shot on the target, up to <c>5 <7>arrows. <a>2s <7>Cooldown.";
    }

    public static void onArrowHit(SkyBlockPlayer shooter, SkyBlockMob mob, double damage, boolean critical) {
        if (UltimateEnchantments.heldLevel(shooter, EnchantmentType.REND) == 0) return;
        Map<UUID, Quills> quills = mob.getTag(QUILLS);
        if (quills == null) {
            quills = new ConcurrentHashMap<>();
            mob.setTag(QUILLS, quills);
        }
        quills.compute(shooter.getUuid(), (_, stuck) -> new Quills(
                Math.min(MAX_ARROWS, (stuck == null ? 0 : stuck.arrows()) + 1),
                critical ? damage : stuck == null ? 0 : stuck.lastCriticalDamage()));
    }

    public static void rip(SkyBlockPlayer player) {
        int level = UltimateEnchantments.heldLevel(player, EnchantmentType.REND);
        if (level == 0 || player.getInstance() == null || player.getAbilityHandler().getBuff(COOLDOWN) > 0) return;

        boolean ripped = false;
        for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), RADIUS)) {
            Map<UUID, Quills> quills = mob.getTag(QUILLS);
            Quills stuck = quills == null ? null : quills.remove(player.getUuid());
            if (stuck == null) continue;
            ripped = true;
            double damage = stuck.arrows() * DAMAGE_PER_LEVEL * level * stuck.lastCriticalDamage();
            if (damage > 0) AttackService.applyHit(player, mob, (float) damage, false, HitType.ENCHANTMENT);
        }
        if (ripped) player.getAbilityHandler().setBuff(COOLDOWN, 1, COOLDOWN_MS);
    }
}
