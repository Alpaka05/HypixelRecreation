package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;

public final class SpiritMaskSecondWindEffect extends ArmorSetEffect {
    private static final long EFFECT_MS = 3_000;

    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(30_000);

    @Override
    public String getName() { return "Second Wind"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Instead of dying, gain <sbstat:speed:+50>",
                "and damage immunity for <a>3 <7>seconds.",
                "<8>Cooldown: <a>30s");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public boolean preventDeath(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (!cooldown.use(player)) return false;
        player.setImmuneUntil(System.currentTimeMillis() + EFFECT_MS);
        player.getStatistics().boostStatistic(TemporaryStatistic.builder()
                .withStatistics(baseStatistic(SPEED, 50))
                .withExpirationInMs(EFFECT_MS)
                .build());
        player.sendMessage("<6>Second Wind Activated<a>! Your Spirit Mask saved your life!");
        return true;
    }
}
