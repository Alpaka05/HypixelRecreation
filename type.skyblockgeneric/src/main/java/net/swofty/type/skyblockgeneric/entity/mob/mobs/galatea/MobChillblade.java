package net.swofty.type.skyblockgeneric.entity.mob.mobs.galatea;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.mob.impl.ProfiledBestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.StandardMobDefinitions;

public class MobChillblade extends ProfiledBestiaryMob {
    public MobChillblade() {
        super(StandardMobDefinitions.CHILLBLADE);
        setItemInMainHand(ItemStack.of(Material.STONE_SWORD));
    }
}
