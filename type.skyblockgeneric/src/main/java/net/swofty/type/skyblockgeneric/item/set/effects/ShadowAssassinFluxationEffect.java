package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

public final class ShadowAssassinFluxationEffect extends ArmorSetEffect {
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(3_000);

    @Override
    public String getName() { return "Fluxation"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("On teleport, regen <b>10 Mana<7>.",
                "<8>Cooldown: <a>3s");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.SHADOW_ASSASSIN_BOOTS); }

    @Override
    public void onTeleport(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (cooldown.use(player)) player.setMana(Math.max(player.getMana(), Math.min(player.getMaxMana(), player.getMana() + 10)));
    }
}
