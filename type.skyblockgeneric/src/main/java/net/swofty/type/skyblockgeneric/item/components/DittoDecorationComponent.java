package net.swofty.type.skyblockgeneric.item.components;

import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

/** The decoration block that a Ditto Blob turns a skinned skull into. */
public class DittoDecorationComponent extends SkyBlockItemComponent {
    private static final String SEPARATOR = ";";

    public DittoDecorationComponent() {
        addInheritedComponent(new SkullHeadComponent(item -> part(item, 0)));
        addInheritedComponent(new CustomDisplayNameComponent(item -> Text.literal(part(item, 1))));
        addInheritedComponent(new PlaceableComponent("DITTO_DECORATION"));
    }

    private static String part(SkyBlockItem item, int index) {
        String[] parts = item.getAttributeHandler().getDittoHead().split(SEPARATOR, 2);
        return index < parts.length ? parts[index] : "";
    }

    /** An item that still holds something would take its contents with it. */
    public static boolean canCopy(SkyBlockItem item) {
        return item.getAmount() == 1 && item.getMaterial() == Material.PLAYER_HEAD
                && item.hasComponent(SkullHeadComponent.class) && !item.hasComponent(DittoDecorationComponent.class)
                && !item.getComponent(SkullHeadComponent.class).getSkullTexture(item).isEmpty()
                && item.getAttributeHandler().getStoredItems().isEmpty();
    }

    public static void copy(SkyBlockItem item) {
        String head = item.getComponent(SkullHeadComponent.class).getSkullTexture(item) + SEPARATOR
                + item.getDisplayNameText().plain();
        item.transformInto(ItemType.DITTO_DECORATION);
        item.getAttributeHandler().setDittoHead(head);
    }
}
