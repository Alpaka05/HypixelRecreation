package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import java.util.function.Consumer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.item.SnowballMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Something a sea creature throws. Flies straight, hits the first player it touches and counts as
 * the creature attacking them, so the damage takes the normal mob-damage path.
 */
final class SeaCreatureProjectile extends Entity {
    private static final int MAX_AGE_TICKS = 60;
    private static final double HIT_RADIUS = 1.2D;

    private final SeaCreatureMob shooter;
    private final Vec perTick;
    private final Consumer<SkyBlockPlayer> onHit;
    private int age;

    private SeaCreatureProjectile(SeaCreatureMob shooter, Material material, Vec perTick, Consumer<SkyBlockPlayer> onHit) {
        super(material == Material.ARROW ? EntityType.ARROW : EntityType.SNOWBALL);
        this.shooter = shooter;
        this.perTick = perTick;
        this.onHit = onHit;
        setNoGravity(true);
        if (getEntityMeta() instanceof SnowballMeta meta) {
            meta.setItem(ItemStack.of(material));
        }
    }

    static void launch(SeaCreatureMob shooter, SkyBlockPlayer target, Material material, double blocksPerTick,
                       Consumer<SkyBlockPlayer> onHit) {
        Instance instance = shooter.getInstance();
        if (instance == null) return;

        Pos from = shooter.getPosition().add(0, shooter.getEyeHeight(), 0);
        Vec aim = target.getPosition().add(0, target.getEyeHeight() * 0.6D, 0).sub(from).asVec();
        if (aim.isZero()) return;

        Vec direction = aim.normalize();
        shooter.lookAt(target);
        new SeaCreatureProjectile(shooter, material, direction.mul(blocksPerTick), onHit)
                .setInstance(instance, from.withDirection(direction));
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null || ++age > MAX_AGE_TICKS || shooter.isRemoved()) {
            remove();
            return;
        }
        Pos next = getPosition().add(perTick);
        if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
            remove();
            return;
        }
        for (Entity nearby : instance.getNearbyEntities(next, HIT_RADIUS)) {
            if (nearby instanceof SkyBlockPlayer player && !player.isDead()) {
                shooter.attack(player, false);
                onHit.accept(player);
                remove();
                return;
            }
        }
        refreshPosition(next);
    }
}
