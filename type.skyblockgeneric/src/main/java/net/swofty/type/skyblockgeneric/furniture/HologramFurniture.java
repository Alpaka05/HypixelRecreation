package net.swofty.type.skyblockgeneric.furniture;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.TextDisplayEntity;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;

import java.util.ArrayList;
import java.util.List;

/** The entities of a Hologram: something to click on, its model and the floating text. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HologramFurniture {
    public static final String NAME = "hologram";
    private static final float SIZE = 0.6F;
    private static final double TEXT_HEIGHT = 1.0;
    private static final int PARTICLE_INTERVAL_TICKS = 10;

    static List<LivingEntity> spawn(FurniturePlacement placement, Instance instance) {
        HologramSettings settings = HologramSettings.of(placement);
        List<LivingEntity> entities = new ArrayList<>();
        entities.add(hitbox(settings));
        if (!settings.modelHidden()) entities.add(model());
        entities.forEach(entity -> entity.setInstance(instance, placement.offset()));
        if (settings.hasText()) {
            LivingEntity text = new TextDisplayEntity(Text.empty(), meta -> meta.setText(text(settings)));
            text.setInstance(instance, placement.offset().add(0, TEXT_HEIGHT, 0));
            entities.add(text);
        }
        return entities;
    }

    /** Players write formatting with {@code &}. Nothing else in their text is interpreted. */
    static Component text(HologramSettings settings) {
        List<Component> lines = settings.lines().stream().filter(line -> !line.isBlank())
                .<Component>map(LegacyComponentSerializer.legacyAmpersand()::deserialize).toList();
        return Component.join(net.kyori.adventure.text.JoinConfiguration.newlines(), lines);
    }

    private static LivingEntity hitbox(HologramSettings settings) {
        LivingEntity hitbox = new LivingEntity(EntityType.INTERACTION) {
            @Override
            public void update(long time) {
                super.update(time);
                if (settings.particles() == null || getAliveTicks() % PARTICLE_INTERVAL_TICKS != 0) return;
                sendPacketToViewers(new ParticlePacket(
                        Particle.DUST.withProperties(new Color(settings.particles().getColor()), 1),
                        getPosition().add(0, SIZE, 0), new Vec(0.3), 0, 3));
            }
        };
        hitbox.setNoGravity(true);
        hitbox.editEntityMeta(InteractionMeta.class, meta -> {
            meta.setWidth(SIZE);
            meta.setHeight(SIZE);
            meta.setResponse(true);
        });
        return hitbox;
    }

    private static LivingEntity model() {
        LivingEntity model = new LivingEntity(EntityType.ITEM_DISPLAY);
        model.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setHasNoGravity(true);
            meta.setTranslation(new Vec(0, SIZE, 0));
            meta.setScale(new Vec(1));
            meta.setItemStack(new NonPlayerItemUpdater(new SkyBlockItem(ItemType.HOLOGRAM)).getUpdatedItem().build());
        });
        return model;
    }

    public static Pos position(double x, double y, double z) {
        return new Pos(x + 0.5, y, z + 0.5);
    }
}
