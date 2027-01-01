package net.swofty.type.skyblockgeneric.potion;

import net.swofty.type.skyblockgeneric.beacon.IslandBeacons;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointActiveEffects;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

public final class ActiveEffectService {
    private static final Tag<ActiveEffects> DUNGEON_EFFECTS = Tag.Transient("dungeon_effects");
    private static final Tag<Map<PotionEffect, Byte>> VANILLA_EFFECTS = Tag.Transient("vanilla_effects");
    private static final long SECOND_MS = 1_000L;
    private static final long STUN_MS = 1_000L;
    private static final Set<PotionEffectType> SELF_STACKING = EnumSet.of(PotionEffectType.SMOLDERING_POLARIZATION);

    private ActiveEffectService() {
    }

    /** Empty for a player whose profile is not loaded. */
    public static ActiveEffects stored(SkyBlockPlayer player) {
        SkyBlockDataHandler data = SkyBlockDataHandler.getUser(player);
        return data == null ? new ActiveEffects() : data.get(SkyBlockDataHandler.Data.ACTIVE_EFFECTS, DatapointActiveEffects.class).getValue();
    }

    /** The Catacombs put every effect from outside on hold and only know what is drunk in the run. */
    public static ActiveEffects active(SkyBlockPlayer player) {
        if (!isDungeon()) return stored(player);
        ActiveEffects effects = player.getTag(DUNGEON_EFFECTS);
        if (effects == null) {
            effects = new ActiveEffects();
            player.setTag(DUNGEON_EFFECTS, effects);
        }
        return effects;
    }

    public static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACTIVE_EFFECTS, DatapointActiveEffects.class)
                .setValue(stored(player));
    }

    public static boolean apply(SkyBlockPlayer player, ActiveEffect effect) {
        ActiveEffects effects = active(player);
        if (SELF_STACKING.contains(effect.type())) {
            effects.extend(effect);
        } else if (!effects.apply(effect)) {
            return false;
        }
        refresh(player);
        return true;
    }

    /** After a change of the effects: saves them and shows what is new right away. */
    public static void refresh(SkyBlockPlayer player) {
        save(player);
        grantAbsorption(player);
        syncVanillaEffects(player);
    }

    public static ItemStatistics statistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        return ItemStatistics.add(active(player).statistics(enemy),
                stored(player).cakeStatistics(System.currentTimeMillis()));
    }

    public static boolean hasMixin(SkyBlockPlayer player, Mixin mixin) {
        ActiveEffects effects = active(player);
        return effects.getGodPotionMs() > 0 && effects.getMixins().containsKey(mixin);
    }

    /** Dodge and Agility each give mob attacks their own chance to miss. */
    public static boolean dodges(SkyBlockPlayer player) {
        return active(player).running().stream()
                .mapToDouble(effect -> effect.type().getDodgeChance(effect.level()))
                .anyMatch(chance -> chance > 0 && ThreadLocalRandom.current().nextDouble(100) < chance);
    }

    public static double bowDamageMultiplier(SkyBlockPlayer player) {
        return 1 + active(player).running().stream().mapToDouble(ActiveEffect::bowDamagePercent).sum() / 100;
    }

    public static double experienceOrbMultiplier(SkyBlockPlayer player) {
        return 1 + active(player).running().stream().mapToDouble(ActiveEffect::experienceOrbPercent).sum() / 100;
    }

    public static double fireDurationMultiplier(SkyBlockPlayer player) {
        return 1 + 0.05 * level(player, PotionEffectType.BURNING);
    }

    public static double knockbackMultiplier(SkyBlockPlayer player) {
        return 1 + 0.2 * level(player, PotionEffectType.KNOCKBACK);
    }

    public static double healingMultiplier(SkyBlockPlayer player) {
        return 1 - PotionEffectType.WOUNDED.getHealingReductionPercent(level(player, PotionEffectType.WOUNDED)) / 100;
    }

    /** The God Potion's Stun does nothing, only a Stun Potion drunk on its own works. */
    public static void onHit(SkyBlockPlayer player, SkyBlockMob mob) {
        ActiveEffects effects = active(player);
        if (mob instanceof SlayerBossMob || effects.getGodPotionMs() > 0) return;
        double chance = PotionEffectType.STUN.getStunChance(level(player, PotionEffectType.STUN));
        if (chance > 0 && ThreadLocalRandom.current().nextDouble(100) < chance) mob.stun(STUN_MS);
    }

    public static int level(SkyBlockPlayer player, PotionEffectType type) {
        return active(player).running().stream().filter(effect -> effect.type() == type)
                .mapToInt(ActiveEffect::level).findFirst().orElse(0);
    }

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("active effects", SkyBlockGenericLoader.getLoadedPlayers(),
                    ActiveEffectService::second);
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }

    static void second(SkyBlockPlayer player) {
        BoosterCookies.second(player, System.currentTimeMillis());
        ActiveEffects effects = active(player);
        effects.tick(SECOND_MS, !HypixelConst.isIslandServer());
        syncVanillaEffects(player);
        List<ActiveEffect> running = effects.running();

        double healing = running.stream().mapToDouble(ActiveEffect::healingPerSecond).sum();
        if (healing > 0 && player.getHealth() < player.getMaxHealth()) player.heal((float) healing);
        double mana = running.stream().mapToDouble(ActiveEffect::manaPerSecond).sum();
        if (mana > 0 && player.getMana() < player.getMaxMana()) {
            player.setMana((float) Math.min(player.getMaxMana(), player.getMana() + mana));
        }
        double poison = running.stream().mapToDouble(effect -> effect.type().getPoisonDamagePerSecond(effect.level())).sum();
        if (poison > 0) player.damage(new Damage(DamageType.MAGIC, null, null, null,
                (float) (poison * AccessoryEffects.poisonDamageMultiplier(player))));
    }

    /** Absorption and Adrenaline do not add up; what is lost comes back only with the next potion or server. */
    private static void grantAbsorption(SkyBlockPlayer player) {
        float absorption = (float) active(player).running().stream().mapToDouble(ActiveEffect::absorption).max().orElse(0);
        if (player.getAdditionalHearts() < absorption) player.setAdditionalHearts(absorption);
    }

    private static void syncVanillaEffects(SkyBlockPlayer player) {
        Map<PotionEffect, Byte> shown = player.getTag(VANILLA_EFFECTS);
        if (shown == null) {
            shown = new HashMap<>();
            player.setTag(VANILLA_EFFECTS, shown);
            grantAbsorption(player);
        }
        Map<PotionEffect, Byte> wanted = new HashMap<>();
        for (ActiveEffect effect : active(player).running()) {
            PotionEffect vanilla = effect.type().getMinestomEffect();
            if (vanilla != null) {
                wanted.merge(vanilla, effect.type().getVanillaAmplifier(effect.level()), (a, b) -> a > b ? a : b);
            }
        }
        IslandBeacons.vanillaEffects(player).forEach((effect, amplifier) ->
                wanted.merge(effect, amplifier, (a, b) -> a > b ? a : b));
        for (PotionEffect effect : List.copyOf(shown.keySet())) {
            if (!wanted.containsKey(effect)) {
                player.removeEffect(effect);
                shown.remove(effect);
            }
        }
        for (Map.Entry<PotionEffect, Byte> effect : wanted.entrySet()) {
            if (effect.getValue().equals(shown.put(effect.getKey(), effect.getValue()))) continue;
            player.addEffect(new Potion(effect.getKey(), effect.getValue(), Potion.INFINITE_DURATION));
        }
    }

    private static boolean isDungeon() {
        return HypixelConst.getTypeLoader() != null
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_DUNGEON;
    }
}
