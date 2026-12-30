package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.interactable.InteractableRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class InteractableComponent extends SkyBlockItemComponent {
    private final BiConsumer<SkyBlockPlayer, SkyBlockItem> rightClickHandler;
    private final BiConsumer<SkyBlockPlayer, SkyBlockItem> leftClickHandler;
    private final BiFunction<SkyBlockPlayer, SkyBlockItem, Boolean> inventoryInteractHandler;
    @Getter
    private final @Nullable BiConsumer<SkyBlockPlayer, Integer> bagHandler;

    public InteractableComponent(BiConsumer<SkyBlockPlayer, SkyBlockItem> rightClickHandler,
                                 BiConsumer<SkyBlockPlayer, SkyBlockItem> leftClickHandler,
                                 BiFunction<SkyBlockPlayer, SkyBlockItem, Boolean> inventoryInteractHandler) {
        this(rightClickHandler, leftClickHandler, inventoryInteractHandler, null);
    }

    private InteractableComponent(BiConsumer<SkyBlockPlayer, SkyBlockItem> rightClickHandler,
                                  BiConsumer<SkyBlockPlayer, SkyBlockItem> leftClickHandler,
                                  BiFunction<SkyBlockPlayer, SkyBlockItem, Boolean> inventoryInteractHandler,
                                  @Nullable BiConsumer<SkyBlockPlayer, Integer> bagHandler) {
        this.rightClickHandler = rightClickHandler;
        this.leftClickHandler = leftClickHandler;
        this.inventoryInteractHandler = inventoryInteractHandler;
        this.bagHandler = bagHandler;
    }

    public InteractableComponent(String handlerId) {
        this(InteractableRegistry.getHandler(handlerId).getRightClickHandler(),
                InteractableRegistry.getHandler(handlerId).getLeftClickHandler(),
                InteractableRegistry.getHandler(handlerId).getInventoryInteractHandler(),
                InteractableRegistry.getHandler(handlerId).getBagHandler());
    }

    public void onRightClick(SkyBlockPlayer player, SkyBlockItem item) {
        if (rightClickHandler != null) rightClickHandler.accept(player, item);
    }

    public void onLeftClick(SkyBlockPlayer player, SkyBlockItem item) {
        if (leftClickHandler != null) leftClickHandler.accept(player, item);
    }

    public boolean onInventoryInteract(SkyBlockPlayer player, SkyBlockItem item) {
        return inventoryInteractHandler != null && inventoryInteractHandler.apply(player, item);
    }
}