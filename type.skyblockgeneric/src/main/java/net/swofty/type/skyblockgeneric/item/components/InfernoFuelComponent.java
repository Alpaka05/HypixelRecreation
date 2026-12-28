package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

@Getter
public class InfernoFuelComponent extends SkyBlockItemComponent {
    private final int speedMultiplier;
    private final ItemType specialty;
    private final int minimumAmount;
    private final int maximumAmount;
    private final boolean hypergolic;

    public InfernoFuelComponent(int speedMultiplier, ItemType specialty, int minimumAmount, int maximumAmount, boolean hypergolic) {
        this.speedMultiplier = speedMultiplier;
        this.specialty = specialty;
        this.minimumAmount = minimumAmount;
        this.maximumAmount = maximumAmount;
        this.hypergolic = hypergolic;
        addInheritedComponent(new MinionFuelComponent(0, Duration.ofDays(1).toMillis()));
    }

    public static @Nullable InfernoFuelComponent of(@Nullable ItemType fuel) {
        if (fuel == null) return null;
        SkyBlockItem item = new SkyBlockItem(fuel);
        return item.hasComponent(InfernoFuelComponent.class) ? item.getComponent(InfernoFuelComponent.class) : null;
    }
}
