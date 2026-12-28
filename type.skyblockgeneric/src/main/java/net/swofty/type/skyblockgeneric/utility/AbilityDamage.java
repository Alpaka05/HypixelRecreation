package net.swofty.type.skyblockgeneric.utility;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.registry.RegistryKey;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.List;

public final class AbilityDamage {
    private AbilityDamage() {
    }

    public static double calculate(ItemStatistics statistics, double baseDamage, double intelligenceScaling) {
        double intelligence = statistics.getOverall(ItemStatistic.INTELLIGENCE);
        double abilityDamage = statistics.getOverall(ItemStatistic.ABILITY_DAMAGE);
        return baseDamage * (1 + intelligence / 100 * intelligenceScaling) * (1 + abilityDamage / 100);
    }

    /** Magic damage dealt directly by an item ability. */
    public static void deal(SkyBlockPlayer player, SkyBlockMob mob, double baseDamage, double intelligenceScaling) {
        deal(player, mob, net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage.initial(player, baseDamage, intelligenceScaling)
                * net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage.againstMob(player, mob), DamageType.MAGIC);
    }

    public static void deal(SkyBlockPlayer player, SkyBlockMob mob, double damage, RegistryKey<DamageType> type) {
        Instance instance = mob.getInstance();
        if (instance == null || mob.isDead() || mob.isRemoved()) return;

        double defense = Math.max(0, mob.getStatistics().getOverall(ItemStatistic.DEFENSE)) * (1 - mob.getBrokenDefense());
        float dealt = (float) (damage * 100 / (100 + defense));
        Pos position = mob.getPosition();
        if (!mob.damage(new Damage(type, null, player, null, dealt))) return;
        new DamageIndicator().damage(dealt).pos(position).critical(false).display(instance);
    }

    public static List<SkyBlockMob> nearbyMobs(Instance instance, Point center, double radius) {
        return instance.getNearbyEntities(center, radius).stream()
                .filter(SkyBlockMob.class::isInstance)
                .map(SkyBlockMob.class::cast)
                .filter(mob -> !mob.isDead() && !mob.isRemoved())
                .sorted(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(center)))
                .toList();
    }
}
