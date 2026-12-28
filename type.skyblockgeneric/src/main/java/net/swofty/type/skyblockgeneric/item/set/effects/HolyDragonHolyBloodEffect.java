package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.Entity;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH_REGENERATION;

public final class HolyDragonHolyBloodEffect extends ArmorSetEffect {
    private static final double RADIUS = 10;

    @Override
    public String getName() { return "Holy Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <sbstat:health_regeneration:+75> to you",
                "and all players within <a>10 <7>blocks.",
                "<8>Effect only applies once!");
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer wearer = context.player();
        for (Entity nearby : wearer.getInstance().getNearbyEntities(wearer.getPosition(), RADIUS)) {
            if (nearby instanceof SkyBlockPlayer player) heal(player);
        }
        heal(wearer);
    }

    private void heal(SkyBlockPlayer player) {
        player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(baseStatistic(HEALTH_REGENERATION, 75))
                .withExpirationInMs(2_000)
                .withDisplayName("Holy Blood")
                .build());
    }
}
