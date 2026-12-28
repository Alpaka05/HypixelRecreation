package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DAMAGE;

public final class WitherbornEffect extends ArmorSetEffect {
    private static final double DAMAGE = 4_000;

    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(30_000);

    @Override
    public String getName() { return "Witherborn"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Spawns a wither minion every <e>30",
                "seconds up to a maximum <a>1 <7>wither.",
                "Your withers will travel to and",
                "explode on nearby enemies.");
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (cooldown.isReady(player) && SeekingMinion.launch(player, EntityType.WITHER, 1, DAMAGE)) cooldown.use(player);
    }
}
