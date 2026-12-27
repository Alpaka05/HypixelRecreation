package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import org.jetbrains.annotations.Nullable;

/**
 * A Yang Glyph after the Voidgloom Seraph has thrown it: a beacon that lands nearby and goes off after 5
 * seconds unless somebody in the fight steps next to it.
 *
 * <p>SkyHanni and Skyblocker follow the flight through an armour stand wearing a beacon and start their
 * countdown when a real beacon block appears within two blocks of that stand, so the stand has to outlive
 * the block's appearance by a moment.
 */
public final class YangGlyph {
    private static final int FLIGHT_TICKS = 20;
    private static final int FUSE_TICKS = 100;
    private static final int STAND_LINGER_TICKS = 2;
    private static final double ARC_HEIGHT = 1.5D;
    private static final double STAND_HEAD_HEIGHT = 1.4D;

    private final Instance instance;
    private final Pos origin;
    private final Point landing;
    private final LivingEntity stand;
    private @Nullable Block replaced;
    private int ticks;

    private YangGlyph(Instance instance, Pos origin, Point landing) {
        this.instance = instance;
        this.origin = origin;
        this.landing = landing;
        this.stand = new LivingEntity(EntityType.ARMOR_STAND);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.editEntityMeta(ArmorStandMeta.class, meta -> meta.setMarker(true));
        stand.setHelmet(ItemStack.of(Material.BEACON));
        stand.setInstance(instance, standPosition(0));
    }

    /** Throws a glyph from {@code origin} to a free spot in sight of it, or returns null if there is none. */
    public static @Nullable YangGlyph launch(Instance instance, Pos origin) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = random.nextDouble(Math.PI * 2);
            double distance = random.nextDouble(2, 7);
            Point column = origin.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
            for (int dy = 1; dy >= -5; dy--) {
                Point spot = new Vec(column.blockX(), column.blockY() + dy, column.blockZ());
                if (isFree(instance, spot) && inSight(instance, origin, spot.add(0.5, 0.5, 0.5))) {
                    return new YangGlyph(instance, origin, spot);
                }
            }
        }
        return null;
    }

    /** Moves the glyph on by one tick. */
    public State tick(Collection<? extends Entity> fighters) {
        ticks++;
        if (ticks < FLIGHT_TICKS) {
            stand.teleport(standPosition(ticks / (double) FLIGHT_TICKS));
            return State.ACTIVE;
        }
        if (ticks == FLIGHT_TICKS) {
            stand.teleport(standPosition(1));
            replaced = instance.getBlock(landing);
            instance.setBlock(landing, Block.BEACON);
        }
        if (ticks == FLIGHT_TICKS + STAND_LINGER_TICKS) {
            stand.remove();
        }
        if (fighters.stream().anyMatch(fighter -> isTouching(fighter.getPosition(), landing))) {
            remove();
            instance.playSound(Sound.sound(Key.key("block.glass.break"), Sound.Source.BLOCK, 1f, 1f), landing);
            return State.SHATTERED;
        }
        if (ticks >= FLIGHT_TICKS + FUSE_TICKS) {
            remove();
            instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.HOSTILE, 2f, 1f), landing);
            return State.EXPLODED;
        }
        return State.ACTIVE;
    }

    public void remove() {
        if (!stand.isRemoved()) {
            stand.remove();
        }
        if (replaced != null) {
            instance.setBlock(landing, replaced);
            replaced = null;
        }
    }

    /** Whether somebody standing at {@code feet} is next to or on top of the beacon. */
    static boolean isTouching(Point feet, Point beacon) {
        return Math.abs(feet.blockX() - beacon.blockX()) <= 1
            && Math.abs(feet.blockZ() - beacon.blockZ()) <= 1
            && feet.y() >= beacon.blockY() - 1
            && feet.y() <= beacon.blockY() + 2;
    }

    private Pos standPosition(double progress) {
        Point target = landing.add(0.5, 0, 0.5);
        return new Pos(
            origin.x() + (target.x() - origin.x()) * progress,
            origin.y() + (target.y() - origin.y()) * progress + Math.sin(progress * Math.PI) * ARC_HEIGHT
                - STAND_HEAD_HEIGHT,
            origin.z() + (target.z() - origin.z()) * progress);
    }

    private static boolean isFree(Instance instance, Point spot) {
        return instance.isChunkLoaded(spot)
            && instance.getBlock(spot).air()
            && instance.getBlock(spot.add(0, 1, 0)).air()
            && instance.getBlock(spot.sub(0, 1, 0)).solid();
    }

    private static boolean inSight(Instance instance, Point from, Point to) {
        Vec path = to.sub(from).asVec();
        int steps = (int) Math.ceil(path.length() * 2);
        for (int step = 1; step <= steps; step++) {
            Point at = from.add(path.mul(step / (double) steps));
            if (!instance.isChunkLoaded(at) || instance.getBlock(at).solid()) {
                return false;
            }
        }
        return true;
    }

    public enum State {
        ACTIVE,
        SHATTERED,
        EXPLODED
    }
}
