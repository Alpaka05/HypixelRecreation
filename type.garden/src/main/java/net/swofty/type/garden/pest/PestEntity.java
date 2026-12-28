package net.swofty.type.garden.pest;

import lombok.Getter;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStackCreator;
import net.swofty.type.skyblockgeneric.garden.GardenData;

import java.util.concurrent.ThreadLocalRandom;

public class PestEntity extends EntityCreature {
    private static final int MAX_HEALTH = 600;
    private static final double WANDER_DISTANCE = 1.5;

    @Getter
    private final GardenData.GardenPestState state;
    @Getter
    private final String pestName;
    private Pos home;
    private double remainingHealth = MAX_HEALTH;

    public PestEntity(GardenData.GardenPestState state, String pestName, String texture) {
        super(EntityType.ARMOR_STAND);
        this.state = state;
        this.pestName = pestName;
        setInvisible(true);
        ArmorStandMeta meta = (ArmorStandMeta) getEntityMeta();
        meta.setHasNoGravity(true);
        meta.setCustomNameVisible(true);
        setHelmet(ItemStackCreator.getStackHead(pestName, texture, 1).build());
        updateName();
    }

    void wander() {
        if (home == null) home = getPosition();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        teleport(home.add(random.nextDouble(-WANDER_DISTANCE, WANDER_DISTANCE), random.nextDouble(WANDER_DISTANCE),
                random.nextDouble(-WANDER_DISTANCE, WANDER_DISTANCE)).withYaw(random.nextInt(360)));
    }

    /** @return whether this damage killed the pest */
    synchronized boolean vacuum(double damage) {
        if (remainingHealth <= 0) return false;
        remainingHealth -= damage;
        updateName();
        return remainingHealth <= 0;
    }

    private void updateName() {
        set(DataComponents.CUSTOM_NAME, Text.of("<2>{} <a>{}<f>/<a>{}<c>❤", pestName,
                StringUtility.commaify((int) Math.max(0, Math.ceil(remainingHealth))), MAX_HEALTH).asComponent());
    }
}
