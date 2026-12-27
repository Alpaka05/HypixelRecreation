package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Left behind by a killed Ashfang summon. A punch sends it flying; it is the only thing that hurts Ashfang. */
public final class BlazingSoul extends LivingEntity {
    static final float DAMAGE = 2_000_000;
    private static final int LIFETIME_TICKS = 200;
    private static final double SPEED = 1;
    private static final double HIT_RADIUS = 2;

    private final AshfangMob ashfang;
    private volatile Vec direction;
    private volatile SkyBlockPlayer launcher;
    private int age;

    BlazingSoul(AshfangMob ashfang) {
        super(EntityType.ARMOR_STAND);
        this.ashfang = ashfang;
        setHasPhysics(false);
        setNoGravity(true);
        setInvisible(true);
        editEntityMeta(ArmorStandMeta.class, meta -> meta.setHasNoBasePlate(true));
        setHelmet(ItemStack.of(Material.SHROOMLIGHT));
    }

    public void launch(SkyBlockPlayer player) {
        launcher = player;
        direction = player.getPosition().direction();
    }

    @Override
    public boolean damage(Damage damage) {
        return false;
    }

    @Override
    public void update(long time) {
        super.update(time);
        if (++age > LIFETIME_TICKS || ashfang.isDead() || ashfang.isRemoved()) {
            remove();
            return;
        }
        if (age % 4 == 0) {
            MinibossCombat.particles(getInstance(), Particle.FLAME, getPosition().add(0, 1.7, 0), 0.2, 3);
        }
        Vec flight = direction;
        if (flight == null) return;
        Pos next = getPosition().add(flight.mul(SPEED));
        if (next.add(0, 1.7, 0).distance(ashfang.getPosition().add(0, 1, 0)) <= HIT_RADIUS) {
            ashfang.damage(new Damage(DamageType.MAGIC, this, launcher, next, DAMAGE));
            remove();
            return;
        }
        if (!getInstance().isChunkLoaded(next) || getInstance().getBlock(next.add(0, 1.7, 0)).solid()) {
            remove();
            return;
        }
        refreshPosition(next);
    }
}
