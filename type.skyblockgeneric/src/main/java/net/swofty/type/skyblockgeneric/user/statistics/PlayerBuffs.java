package net.swofty.type.skyblockgeneric.user.statistics;

import net.swofty.type.skyblockgeneric.item.handlers.HamRadios;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacons;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.deployable.Deployables;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.ActiveEffects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** What potions, cakes, the Booster Cookie, deployables, the beacon and the Ham Radio add to the statistics. */
public final class PlayerBuffs {
    private PlayerBuffs() {
    }

    public static ItemStatistics statistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        ItemStatistics total = ItemStatistics.add(ActiveEffectService.statistics(player, enemy), Deployables.statistics(player));
        total = ItemStatistics.add(total, BoosterCookies.getStatistics(player));
        total = ItemStatistics.add(total, IslandBeacons.statistics(player));
        return ItemStatistics.add(total, HamRadios.statistics(player));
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
        sources.put("Community Center", BoosterCookies.getStatistics(player));
        sources.put("Beacon", IslandBeacons.statistics(player));
        sources.put("Blazetekk™ Ham Radio", HamRadios.statistics(player));
        return sources;
    }
}
