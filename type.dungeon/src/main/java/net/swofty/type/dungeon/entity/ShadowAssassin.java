package net.swofty.type.dungeon.entity;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Waits unseen until a player comes close, then keeps appearing behind the closest one, where it hits harder. */
public final class ShadowAssassin extends CatacombsHumanMob {
    private static final double AMBUSH_RANGE = 8;
    private static final double TELEPORT_RANGE = 16;
    private static final int TELEPORT_TICKS = 60;
    private static final double BACKSTAB_MULTIPLIER = 2;

    private volatile boolean revealed;
    private volatile boolean backstabbing;
    private int ticks;

    public ShadowAssassin(CatacombsGame game, Stats stats, Runnable onDeath) {
        super(game, stats, stats.displayName(), Behaviour.MELEE, onDeath);
        setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.of(Material.IRON_SWORD));
        setVisibleToPlayers(false);
    }

    private void reveal() {
        if (revealed) return;
        revealed = true;
        setVisibleToPlayers(true);
    }

    @Override
    public void aiTick(long time) {
        if (!revealed && !targetsWithin(AMBUSH_RANGE).isEmpty()) reveal();
        if (!revealed) return;
        super.aiTick(time);
        if (isFrozen() || isDead() || ticks++ % TELEPORT_TICKS != 0) return;
        List<DungeonPlayer> targets = targetsWithin(TELEPORT_RANGE);
        if (!targets.isEmpty()) teleportBehind(targets.getFirst());
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        boolean applied = super.damage(damage);
        if (applied && !isDead()) reveal();
        return applied;
    }

    @Override
    public void attack(@NotNull Entity target, boolean swingHand) {
        backstabbing = WeaponPassives.isBehind(getPosition(), target.getPosition());
        try {
            super.attack(target, swingHand);
        } finally {
            backstabbing = false;
        }
    }

    @Override
    public double getDamageMultiplier() {
        return super.getDamageMultiplier() * (backstabbing ? BACKSTAB_MULTIPLIER : 1);
    }
}
