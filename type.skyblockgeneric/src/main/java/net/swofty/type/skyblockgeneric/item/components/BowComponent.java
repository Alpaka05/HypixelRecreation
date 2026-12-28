package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.bow.BowHandler;
import net.swofty.type.skyblockgeneric.item.handlers.bow.BowRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * How a bow shoots. Every {@code STANDARD_ITEM} of type BOW comes with the standard handler; an explicit
 * {@code BOW} or {@code SHORT_BOW} component replaces it.
 */
@Getter
public class BowComponent extends SkyBlockItemComponent {
    private final BowHandler shootHandler;
    private final boolean shouldBeArrow;

    public BowComponent(BowHandler shootHandler, boolean shouldBeArrow) {
        this.shootHandler = shootHandler;
        this.shouldBeArrow = shouldBeArrow;
    }

    public BowComponent(String handlerId, boolean shouldBeArrow) {
        this(BowRegistry.getHandler(handlerId), shouldBeArrow);
    }

    public static @Nullable BowComponent of(SkyBlockItem item) {
        if (item.hasComponent(ShortBowComponent.class)) return item.getComponent(ShortBowComponent.class);
        return item.hasComponent(BowComponent.class) ? item.getComponent(BowComponent.class) : null;
    }

    public void onBowShoot(SkyBlockPlayer player, SkyBlockItem item, double power) {
        if (shootHandler != null) {
            shootHandler.onShoot(player, item, power);
        }
    }
}
