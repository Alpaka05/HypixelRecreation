package net.swofty.type.skyblockgeneric.deployable;

import lombok.Getter;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The floating head of a Power Orb with its seconds left, or a flare that rises into the sky. */
@Getter
class DeployedOrb extends LivingEntity {
    private static final ItemStatistics JALAPENO_STATISTICS = ItemStatistics.builder()
            .withBase(ItemStatistic.CRITICAL_DAMAGE, 5D).withBase(ItemStatistic.CRITICAL_CHANCE, 1D).build();
    private static final double FLARE_HEIGHT = 20;
    private static final double FLARE_RISE_PER_TICK = 0.5;
    private static final float SPIN_PER_TICK = 6;

    private final SkyBlockPlayer owner;
    private final Deployable deployable;
    private final boolean jalapeno;
    private final ItemStatistics statistics;
    private final Pos centre;
    private int secondsLeft;

    DeployedOrb(SkyBlockPlayer owner, Deployable deployable, boolean jalapeno) {
        super(EntityType.ARMOR_STAND);
        this.owner = owner;
        this.deployable = deployable;
        this.jalapeno = jalapeno;
        this.statistics = jalapeno ? ItemStatistics.add(deployable.getStatistics(), JALAPENO_STATISTICS) : deployable.getStatistics();
        this.centre = owner.getPosition().withView(0, 0);
        this.secondsLeft = deployable.getSeconds() * PetItemComponent.deployableDuration(owner);

        setNoGravity(true);
        hasPhysics = false;
        editEntityMeta(ArmorStandMeta.class, meta -> {
            meta.setInvisible(true);
            meta.setMarker(true);
            meta.setHasNoBasePlate(true);
        });
        setHelmet(ItemStacks.head(deployable.getTexture(), "").build());
        updateName();
    }

    Pos startPosition() {
        return centre;
    }

    boolean covers(Pos position) {
        return position.distanceSquared(centre) <= deployable.getRange() * deployable.getRange();
    }

    /** False once it is over: time is up, its owner has left, or walked away from their flare. */
    boolean countDown() {
        secondsLeft--;
        updateName();
        return secondsLeft > 0 && !owner.isRemoved() && owner.getInstance() == getInstance()
                && (!deployable.isFlare() || covers(owner.getPosition()));
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (isRemoved() || getInstance() == null) return;
        Pos position = getPosition();
        if (deployable.isFlare()) {
            if (position.y() < centre.y() + FLARE_HEIGHT) teleport(position.add(0, FLARE_RISE_PER_TICK, 0));
        } else {
            setView(position.yaw() + SPIN_PER_TICK, 0);
        }
    }

    private void updateName() {
        if (deployable.isFlare()) return;
        set(DataComponents.CUSTOM_NAME,
                Text.of(deployable.getColor() + "{} <e>{}s", deployable.getDisplayName(), secondsLeft).asComponent());
        setCustomNameVisible(true);
    }
}
