package net.swofty.type.skyblockgeneric.item.set.effects;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;

import java.util.List;

public final class ReaperEnrageEffect extends ArmorSetEffect {
    private static final Tag<Long> LAST_USE = Tag.Transient("reaper_enrage");
    private static final long COOLDOWN_MS = 25_000L;
    private static final long DURATION_MS = 6_000L;
    private static final ItemStatistics BONUS = ItemStatistics.builder()
            .withBase(ItemStatistic.SPEED, 100D)
            .withBase(ItemStatistic.DAMAGE, 100D)
            .withBase(ItemStatistic.STRENGTH, 100D)
            .build();

    @Override
    public String getName() { return "Enrage"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Sneak to gain <sbstat:speed:+100>, <sbstat:damage:+100>, and <sbstat:strength:+100> for 6 seconds.", "<8>Cooldown: <a>25s");
    }

    public static void activate(SkyBlockPlayer player) {
        long now = System.currentTimeMillis();
        Long lastUse = player.getTag(LAST_USE);
        if (player.getArmorSet() != ArmorSetRegistry.REAPER || lastUse != null && now - lastUse < COOLDOWN_MS) return;

        player.setTag(LAST_USE, now);
        player.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                .withStatistics(_ -> BONUS)
                .withExpiry(wearer -> System.currentTimeMillis() < now + DURATION_MS
                        && wearer.getArmorSet() == ArmorSetRegistry.REAPER)
                .build());
        player.playSound(Sound.sound(Key.key("entity.zombie_villager.cure"), Sound.Source.PLAYER, 0.5f, 1.5f));
    }
}
