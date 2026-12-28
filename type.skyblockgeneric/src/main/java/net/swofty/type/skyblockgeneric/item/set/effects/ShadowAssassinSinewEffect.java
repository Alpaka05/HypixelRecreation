package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.List;
import java.util.Set;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class ShadowAssassinSinewEffect extends ArmorSetEffect {
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(3_000);

    @Override
    public String getName() { return "Sinew"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("On teleport, gain <sbstat:strength:+10> for",
                "<a>10 <7>seconds.",
                "<8>Cooldown: <a>3s");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.SHADOW_ASSASSIN_CHESTPLATE); }

    @Override
    public void onTeleport(ArmorSetContext context) {
        if (!cooldown.use(context.player())) return;
        context.player().getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(baseStatistic(STRENGTH, 10))
                .withExpirationInMs(10_000)
                .withDisplayName("Sinew")
                .build());
    }
}
