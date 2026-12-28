package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

public final class ShadowAssassinSalubriousEffect extends ArmorSetEffect {
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(3_000);

    @Override
    public String getName() { return "Salubrious"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("On kill, heal <c>+15❤<7>.",
                "<8>Cooldown: <a>3s");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.SHADOW_ASSASSIN_LEGGINGS); }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        if (cooldown.use(context.player())) context.player().heal(15);
    }
}
