package net.swofty.type.skyblockgeneric.user.statistics;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.deployable.Deployables;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.ActiveEffects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** What potions, cakes, the Booster Cookie and deployables add to the statistics. */
public final class PlayerBuffs {
    private static final ItemStatistics COOKIE = cookieStatistics();

    private PlayerBuffs() {
    }

    public static ItemStatistics statistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        ItemStatistics total = ItemStatistics.add(ActiveEffectService.statistics(player, enemy), Deployables.statistics(player));
        return player.isBoosterCookieActive() ? ItemStatistics.add(total, COOKIE) : total;
    }

    static Map<String, ItemStatistics> sources(SkyBlockPlayer player) {
        Map<String, ItemStatistics> sources = new LinkedHashMap<>();
        ActiveEffects effects = ActiveEffectService.active(player);
        for (ActiveEffect effect : effects.running()) {
            sources.put(effect.type().getLevelDisplay(effect.level()), effect.statistics());
        }
        if (effects.getGodPotionMs() > 0) {
            effects.getMixins().keySet().forEach(mixin ->
                    sources.put(mixin.itemName(), mixin.statistics(null)));
        }
        sources.put("Century Cakes", ActiveEffectService.stored(player).cakeStatistics(System.currentTimeMillis()));
        sources.put(Deployables.displayName(player), Deployables.statistics(player));
        if (player.isBoosterCookieActive()) sources.put("Booster Cookie", COOKIE);
        return sources;
    }

    private static ItemStatistics cookieStatistics() {
        ItemStatistics.Builder builder = ItemStatistics.builder().withBase(ItemStatistic.MAGIC_FIND, 10D);
        ItemStatistic.WISDOM_STATS.forEach(wisdom -> builder.withBase(wisdom, 25D));
        return builder.build();
    }
}
