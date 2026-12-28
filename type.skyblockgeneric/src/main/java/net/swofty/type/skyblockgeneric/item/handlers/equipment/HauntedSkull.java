package net.swofty.type.skyblockgeneric.item.handlers.equipment;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;

import java.util.List;

/** The skulls the Soulweaver Gloves summon: they circle their owner until they hit an enemy. */
final class HauntedSkull extends Entity {
    static final int INTERVAL_SECONDS = 15;
    private static final int MAXIMUM = 3;
    private static final long STUN_MS = 2_000;
    private static final double WEAKENING_PERCENT = 5;
    // Hypixel does not publish the numbers below.
    private static final double RADIUS = 2.5;
    private static final double RADIANS_PER_TICK = Math.PI / 40;

    private final SkyBlockPlayer owner;
    private double angle;

    private HauntedSkull(SkyBlockPlayer owner, double angle) {
        super(EntityType.ITEM_DISPLAY);
        this.owner = owner;
        this.angle = angle;
        setNoGravity(true);
        editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setItemStack(ItemStack.of(Material.SKELETON_SKULL));
            meta.setPosRotInterpolationDuration(1);
        });
    }

    static void summon(SkyBlockPlayer player) {
        if (player.getInstance() == null) return;
        List<HauntedSkull> skulls = player.getInstance().getNearbyEntities(player.getPosition(), RADIUS * 4).stream()
                .filter(HauntedSkull.class::isInstance).map(HauntedSkull.class::cast)
                .filter(skull -> skull.owner == player).toList();
        if (skulls.size() >= MAXIMUM) return;
        double angle = skulls.isEmpty() ? 0 : skulls.getLast().angle + 2 * Math.PI / MAXIMUM;
        HauntedSkull skull = new HauntedSkull(player, angle);
        skull.setInstance(player.getInstance(), skull.orbit());
    }

    private Pos orbit() {
        return owner.getPosition().add(Math.cos(angle) * RADIUS, 1, Math.sin(angle) * RADIUS)
                .withYaw((float) Math.toDegrees(angle));
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (owner.isRemoved() || owner.getInstance() != getInstance()) {
            remove();
            return;
        }
        angle += RADIANS_PER_TICK;
        teleport(orbit());
        for (SkyBlockMob mob : AbilityDamage.nearbyMobs(getInstance(), getPosition(), 1.2)) {
            mob.stun(STUN_MS);
            mob.reduceDamage(WEAKENING_PERCENT, STUN_MS);
            remove();
            return;
        }
    }
}
