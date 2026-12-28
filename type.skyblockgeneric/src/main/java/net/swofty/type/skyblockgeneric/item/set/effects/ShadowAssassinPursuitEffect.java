package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.List;
import java.util.Set;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;

public final class ShadowAssassinPursuitEffect extends ArmorSetEffect {
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(3_000);

    @Override
    public String getName() { return "Pursuit"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("On teleport, gain <8>invisibility <7>and <f>+20",
                "<f>Speed <7>for <a>10 <7>seconds.",
                "<8>Cooldown: <a>3s");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.SHADOW_ASSASSIN_HELMET); }

    @Override
    public void onTeleport(ArmorSetContext context) {
        if (!cooldown.use(context.player())) return;
        context.player().addEffect(new Potion(PotionEffect.INVISIBILITY, (byte) 0, 200));
        context.player().getStatistics().refreshStatistic(TemporaryStatistic.builder()
                .withStatistics(baseStatistic(SPEED, 20))
                .withExpirationInMs(10_000)
                .withDisplayName("Pursuit")
                .build());
    }
}
