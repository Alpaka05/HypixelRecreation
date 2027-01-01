package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Ranger Wolf's projectile: flies straight, hits the first player it touches, stops at blocks. */
final class WolfSpit extends Entity {
    private static final int MAX_AGE_TICKS = 60;
    private static final double BLOCKS_PER_TICK = 0.9;

    private final Vec perTick;
    private final Consumer<SkyBlockPlayer> onHit;
    private int age;

    private WolfSpit(Vec direction, Consumer<SkyBlockPlayer> onHit) {
        super(EntityType.LLAMA_SPIT);
        this.perTick = direction.mul(BLOCKS_PER_TICK);
        this.onHit = onHit;
        setNoGravity(true);
    }

    static void shoot(SkyBlockMob shooter, Point target, Consumer<SkyBlockPlayer> onHit) {
        Instance instance = shooter.getInstance();
        if (instance == null) {
            return;
        }
        Pos from = shooter.getPosition().add(0, shooter.getEyeHeight(), 0);
        Vec aim = target.add(0, 1, 0).sub(from).asVec();
        if (!aim.isZero()) {
            new WolfSpit(aim.normalize(), onHit).setInstance(instance, from);
            instance.playSound(Sound.sound(Key.key("entity.llama.spit"), Sound.Source.HOSTILE, 1f, 1f), from);
        }
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null || ++age > MAX_AGE_TICKS) {
            remove();
            return;
        }
        Pos next = getPosition().add(perTick);
        if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
            remove();
            return;
        }
        for (Entity nearby : instance.getNearbyEntities(next, 1.2)) {
            if (nearby instanceof SkyBlockPlayer player && !player.isDead()) {
                onHit.accept(player);
                remove();
                return;
            }
        }
        refreshPosition(next);
    }
}
