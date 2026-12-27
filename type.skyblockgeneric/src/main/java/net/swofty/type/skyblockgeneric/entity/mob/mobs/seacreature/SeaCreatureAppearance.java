package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.entity.metadata.avatar.MannequinMeta;
import net.minestom.server.entity.metadata.cube.SlimeMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.player.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public record SeaCreatureAppearance(
        @Nullable PlayerSkin skin,
        Map<EquipmentSlot, ItemStack> equipment,
        int slimeSize,
        boolean invisible
) {
    void apply(EntityCreature mob) {
        if (skin != null) {
            mob.editEntityMeta(MannequinMeta.class, meta -> meta.setProfile(new ResolvableProfile(skin)));
        }
        if (slimeSize > 0) {
            mob.editEntityMeta(SlimeMeta.class, meta -> meta.setSize(slimeSize));
        }
        mob.setInvisible(invisible);
        equipment.forEach(mob::setEquipment);
    }
}
