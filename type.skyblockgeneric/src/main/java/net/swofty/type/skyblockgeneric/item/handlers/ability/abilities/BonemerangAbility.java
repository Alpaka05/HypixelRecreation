package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionArrowDamageMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class BonemerangAbility extends RegisteredAbility {
    private static final double RANGE = 13.5;
    private static final int MAX_PIERCED = 10;
    private static final long SHATTER_MS = 3000;
    private static final double RETURN_MULTIPLIER = 2;
    private static final double BLOCKS_PER_TICK = 1;
    private static final double CATCH_DISTANCE = 1.5;
    private static final double MAX_FLIGHT = 80;

    public BonemerangAbility() {
        super("SWING", "Swing",
                (_, _) -> "<7>Throw the bone a short distance, dealing the damage an arrow would.\n\n<7>Deals <c>double damage <7>when coming back. Pierces up to <e>10 <7>foes.",
                AbilityActivation.RIGHT_CLICK, 0, new NoAbilityCost(),
                (player, item, _, _) -> swing(player, item));
    }

    private static boolean swing(SkyBlockPlayer player, SkyBlockItem item) {
        String thrown = "BONEMERANG_" + item.getAttributeHandler().getUniqueTrackedID();
        if (player.getAbilityHandler().getBuff(thrown) > 0) return false;
        player.getAbilityHandler().setBuff(thrown, 1, (long) (MAX_FLIGHT / BLOCKS_PER_TICK * 50));

        AtomicBoolean returning = new AtomicBoolean();
        AtomicBoolean caught = new AtomicBoolean();
        AtomicInteger pierced = new AtomicInteger();
        AbilityProjectile bone = AbilityProjectile.ofItem(player, Material.BONE, BLOCKS_PER_TICK);
        bone.maxDistance(MAX_FLIGHT)
                .steering(velocity -> {
                    if (bone.travelled() < RANGE) return velocity;
                    if (returning.compareAndSet(false, true)) bone.forgetHitMobs();
                    var toPlayer = player.getPosition().add(0, player.getEyeHeight(), 0).sub(bone.getPosition()).asVec();
                    if (toPlayer.length() <= CATCH_DISTANCE) {
                        caught.set(true);
                        player.getAbilityHandler().removeBuff(thrown);
                        bone.remove();
                        return velocity;
                    }
                    return toPlayer.normalize().mul(BLOCKS_PER_TICK);
                })
                .onMobHit(mob -> {
                    PlayerActionArrowDamageMob.hit(player, mob, null, returning.get() ? RETURN_MULTIPLIER : 1);
                    return pierced.incrementAndGet() <= MAX_PIERCED;
                })
                .onEnd(_ -> {
                    if (!caught.get()) player.getAbilityHandler().setBuff(thrown, 1, SHATTER_MS);
                })
                .launch();
        return true;
    }
}
