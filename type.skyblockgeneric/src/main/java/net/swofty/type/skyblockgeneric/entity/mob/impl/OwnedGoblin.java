package net.swofty.type.skyblockgeneric.entity.mob.impl;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A goblin found while mining. Only its finder can hurt it, and as a Shielded mob it takes one damage per hit.
 */
@Getter
@Setter
public abstract class OwnedGoblin extends BestiaryMob {
    private @Nullable UUID owner;

    protected OwnedGoblin() {
        super(EntityType.PLAYER);
    }

    public abstract boolean isDiamond();

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (owner != null && (damage.getAttacker() == null || !owner.equals(damage.getAttacker().getUuid()))) return false;
        damage.setAmount(1);
        return super.damage(damage);
    }
}
