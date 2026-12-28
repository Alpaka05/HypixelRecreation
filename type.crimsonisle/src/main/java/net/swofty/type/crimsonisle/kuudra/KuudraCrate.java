package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import org.jetbrains.annotations.Nullable;

/**
 * A supply crate or fuel cell in the lava. As on Hypixel it is a huge item in the hand of an invisible giant,
 * because client mods find the crates by those giants.
 */
@Getter
class KuudraCrate {
    static final double EDGE = KuudraArena.PLATFORM_RADIUS + 1.5;
    private static final double SPAWN = KuudraArena.PLATFORM_RADIUS + 14;
    private static final Pos ITEM_IN_HAND = new Pos(-1.9, 9, 4.08);
    private static final String FUEL_TEXTURE = "fd72deb1ab0033b42b0a12efcf483f0fba26dc51ded3919ebadb70f9657a1f61";

    private final boolean fuel;
    private final Pos spot;
    private final LivingEntity giant = new LivingEntity(EntityType.GIANT);
    private final Entity hitbox = new Entity(EntityType.INTERACTION);
    private final NameTagStand hint = new NameTagStand(Text.empty());
    private double distance = SPAWN;
    @Setter
    private @Nullable KuudraMember holder;

    KuudraCrate(Instance instance, Pos spot, boolean fuel) {
        this.fuel = fuel;
        this.spot = spot;
        giant.setInvisible(true);
        giant.setNoGravity(true);
        giant.setEquipment(EquipmentSlot.MAIN_HAND, fuel
                ? ItemStacks.head(FUEL_TEXTURE, "<a>Ballista Fuel Cell").build() : ItemStack.of(Material.CHEST));
        hitbox.setNoGravity(true);
        hitbox.editEntityMeta(InteractionMeta.class, meta -> {
            meta.setWidth(4);
            meta.setHeight(4);
            meta.setResponse(true);
        });
        giant.setInstance(instance, giantPosition());
        hitbox.setInstance(instance, position());
        hint.setInstance(instance, position().add(0, 3, 0));
        showHint();
    }

    Pos position() {
        return KuudraArena.towards(spot, distance);
    }

    private Pos giantPosition() {
        return position().sub(ITEM_IN_HAND);
    }

    boolean isWithinReach() {
        return distance <= EDGE;
    }

    void pull(double blocks) {
        distance = Math.max(EDGE, distance - blocks);
        giant.teleport(giantPosition());
        hitbox.teleport(position());
        hint.teleport(position().add(0, 3, 0));
        showHint();
    }

    void sinkBack() {
        holder = null;
        distance = SPAWN;
        setVisible(true);
        pull(0);
    }

    void setVisible(boolean visible) {
        giant.setAutoViewable(visible);
        hitbox.setAutoViewable(visible);
        hint.setAutoViewable(visible);
    }

    private void showHint() {
        hint.setText(isWithinReach() ? Text.of("<a><l>CLICK TO PICK UP") : Text.empty());
    }

    void remove() {
        giant.remove();
        hitbox.remove();
        hint.remove();
    }
}
