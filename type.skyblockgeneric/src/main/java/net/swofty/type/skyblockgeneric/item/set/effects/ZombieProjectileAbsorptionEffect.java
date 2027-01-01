package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.tag.Tag;
import net.minestom.server.timer.Task;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HealOverTime;

import java.util.List;

public final class ZombieProjectileAbsorptionEffect extends ArmorSetEffect {
    private static final Tag<Task> ACTIVE_HEAL = Tag.Transient("zombie_projectile_absorption");

    @Override
    public String getName() { return "Projectile Absorption"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Heals the wearer for <c>10❤ <7>per second",
                "for <a>5 <7>seconds when hit by a", "projectile.");
    }

    /** Triggers on projectiles, and on every hit while the Reaper Mask is worn. */
    public static void onHit(SkyBlockPlayer player, boolean projectile) {
        if (player.getArmorSet() != ArmorSetRegistry.ZOMBIE) return;
        ItemType helmet = new SkyBlockItem(player.getHelmet()).getAttributeHandler().getPotentialType();
        boolean reaperMask = helmet == ItemType.REAPER_MASK || helmet == ItemType.STARRED_REAPER_MASK;
        if (projectile || reaperMask) HealOverTime.start(player, ACTIVE_HEAL, 10, 5);
    }
}
