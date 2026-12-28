package net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky;

import net.minestom.server.entity.metadata.monster.zombie.ZombieMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.mob.impl.SpookyMobDefinitions;

public class MobTrickOrTreater extends SpookyFestivalMob {
    public MobTrickOrTreater() {
        super(SpookyMobDefinitions.TRICK_OR_TREATER);
        editEntityMeta(ZombieMeta.class, meta -> meta.setBaby(true));
        wearHead();
        setChestplate(ItemStack.of(Material.LEATHER_CHESTPLATE));
        setLeggings(ItemStack.of(Material.LEATHER_LEGGINGS));
        setBoots(ItemStack.of(Material.LEATHER_BOOTS));
    }
}
