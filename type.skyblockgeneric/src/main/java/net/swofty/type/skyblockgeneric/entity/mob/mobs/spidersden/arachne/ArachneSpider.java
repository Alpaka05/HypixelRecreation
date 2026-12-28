package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import org.jetbrains.annotations.NotNull;

/** Arachne and her kin only take melee damage. */
abstract class ArachneSpider extends ProfiledBestiaryMob {
    protected ArachneSpider(MobDefinition definition) {
        super(definition);
    }

    protected boolean isImmuneTo(Damage damage) {
        return damage.getType().equals(DamageType.MAGIC);
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        return !isImmuneTo(damage) && super.damage(damage);
    }
}
