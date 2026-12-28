package net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyFestival;

import java.util.List;

/** Roams the Hub during the nights of the Spooky Festival and is gone when the festival is over. */
public abstract class SpookyFestivalMob extends ProfiledBestiaryMob {
    private static final int FESTIVAL_CHECK_TICKS = 100;

    protected SpookyFestivalMob(MobDefinition definition) {
        super(definition);
    }

    protected void wearHead() {
        setHelmet(ItemStacks.head(definition.guiMaterial().texture(), Text.empty(), List.of()).build());
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return SpookyFestival.isActive() && SpookyFestival.isNight();
    }

    /** Shielded mobs take one point of damage per hit. */
    @Override
    public boolean damage(Damage damage) {
        damage.setAmount(Math.min(1F, damage.getAmount()));
        return super.damage(damage);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (getAliveTicks() % FESTIVAL_CHECK_TICKS == 0 && !isDead() && !isRemoved() && hasOutstayed()) {
            despawnQuietly();
        }
    }

    protected boolean hasOutstayed() {
        return !SpookyFestival.isActive();
    }
}
