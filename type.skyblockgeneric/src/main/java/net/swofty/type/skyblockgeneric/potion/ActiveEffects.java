package net.swofty.type.skyblockgeneric.potion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Getter;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

/** The temporary effects of a profile. Potions only run out while their owner plays, cakes in real time. */
@Getter
public final class ActiveEffects {
    private final Map<PotionEffectType, ActiveEffect> potions = new ConcurrentHashMap<>();
    private final Map<Mixin, Long> mixins = new ConcurrentHashMap<>();
    private final Map<CenturyCake, Long> cakes = new ConcurrentHashMap<>();
    private final Set<PotionEffectType> disabled = ConcurrentHashMap.newKeySet();
    private volatile long godPotionMs;
    private volatile @Nullable ItemStatistics statistics;

    /** Replaces a running effect of the same kind unless that one is stronger. */
    public boolean apply(ActiveEffect effect) {
        ActiveEffect running = potions.get(effect.type());
        if (running != null && running.level() > effect.level()) return false;
        potions.put(effect.type(), effect);
        statistics = null;
        return true;
    }

    public void extend(ActiveEffect effect) {
        potions.merge(effect.type(), effect,
                (running, added) -> added.withRemaining(running.remainingMs() + added.remainingMs()));
        statistics = null;
    }

    public void addGodPotion(long durationMs) {
        godPotionMs += durationMs;
        statistics = null;
    }

    public void addMixin(Mixin mixin, long durationMs) {
        mixins.merge(mixin, durationMs, Long::sum);
        statistics = null;
    }

    /** Whether the cake was still active and is only refreshed. */
    public boolean eat(CenturyCake cake, long now) {
        Long until = cakes.put(cake, now + CenturyCake.DURATION_MS);
        statistics = null;
        return until != null && until > now;
    }

    public void toggle(PotionEffectType type) {
        if (!disabled.remove(type)) disabled.add(type);
        statistics = null;
    }

    public void clearPotions() {
        potions.clear();
        mixins.clear();
        godPotionMs = 0;
        statistics = null;
    }

    public boolean has(PotionEffectType type) {
        return running().stream().anyMatch(effect -> effect.type() == type);
    }

    /** Everything that works right now: the God Potion takes precedence over potions of the same kind. */
    public List<ActiveEffect> running() {
        List<ActiveEffect> running = new ArrayList<>(listed());
        running.removeIf(effect -> disabled.contains(effect.type()));
        return running;
    }

    /** All effects including the ones switched off by their owner. */
    public List<ActiveEffect> listed() {
        List<ActiveEffect> listed = new ArrayList<>();
        long god = godPotionMs;
        if (god > 0) GodPotion.EFFECTS.forEach(effect -> listed.add(effect.withRemaining(god)));
        potions.values().stream()
                .filter(effect -> god <= 0 || !GodPotion.contains(effect.type()))
                .forEach(listed::add);
        return listed;
    }

    public ItemStatistics statistics(@Nullable LivingEntity enemy) {
        ItemStatistics total = statistics;
        if (total == null) {
            total = ItemStatistics.empty();
            for (ActiveEffect effect : running()) total = ItemStatistics.add(total, effect.statistics());
            if (godPotionMs > 0) {
                for (Mixin mixin : mixins.keySet()) total = ItemStatistics.add(total, mixin.statistics(null));
            }
            statistics = total;
        }
        if (enemy != null && godPotionMs > 0 && mixins.containsKey(Mixin.WOLF_FUR)) {
            total = ItemStatistics.add(total, Mixin.WOLF_FUR.statistics(enemy));
        }
        return total;
    }

    public ItemStatistics cakeStatistics(long now) {
        ItemStatistics total = ItemStatistics.empty();
        for (Map.Entry<CenturyCake, Long> cake : cakes.entrySet()) {
            if (cake.getValue() > now) total = ItemStatistics.add(total, cake.getKey().statistics());
        }
        return total;
    }

    /** Moves the clocks on. The God Potion and its mixins stand still on private islands. */
    public void tick(long elapsedMs, boolean godPotionRuns) {
        potions.replaceAll((_, effect) -> effect.withRemaining(effect.remainingMs() - elapsedMs));
        boolean expired = potions.values().removeIf(effect -> effect.remainingMs() <= 0);
        if (godPotionRuns && godPotionMs > 0) {
            mixins.replaceAll((_, remaining) -> remaining - elapsedMs);
            expired |= mixins.values().removeIf(remaining -> remaining <= 0);
            godPotionMs = Math.max(0, godPotionMs - elapsedMs);
            expired |= godPotionMs == 0;
        }
        cakes.values().removeIf(until -> until <= System.currentTimeMillis());
        if (expired) statistics = null;
    }

    public String serialize() {
        JSONArray potionArray = new JSONArray();
        potions.values().forEach(effect -> potionArray.put(new JSONObject()
                .put("type", effect.type().name())
                .put("level", effect.level())
                .put("remaining", effect.remainingMs())
                .putOpt("brew", effect.brew() == null ? null : effect.brew().name())));
        JSONObject mixinObject = new JSONObject();
        mixins.forEach((mixin, remaining) -> mixinObject.put(mixin.name(), remaining));
        JSONObject cakeObject = new JSONObject();
        cakes.forEach((cake, until) -> cakeObject.put(cake.name(), until));
        JSONArray disabledArray = new JSONArray();
        disabled.forEach(type -> disabledArray.put(type.name()));
        return new JSONObject()
                .put("potions", potionArray)
                .put("god_potion", godPotionMs)
                .put("mixins", mixinObject)
                .put("cakes", cakeObject)
                .put("disabled", disabledArray)
                .toString();
    }

    public static ActiveEffects deserialize(String json) {
        ActiveEffects effects = new ActiveEffects();
        JSONObject object = new JSONObject(json);
        effects.godPotionMs = object.optLong("god_potion");
        for (Object entry : object.optJSONArray("potions", new JSONArray())) {
            JSONObject potion = (JSONObject) entry;
            PotionEffectType type = PotionEffectType.fromName(potion.optString("type"));
            if (type == null) continue;
            effects.potions.put(type, new ActiveEffect(type, potion.optInt("level", 1),
                    Brew.fromName(potion.optString("brew", null)), potion.optLong("remaining")));
        }
        JSONObject mixinObject = object.optJSONObject("mixins", new JSONObject());
        for (String name : mixinObject.keySet()) {
            Mixin mixin = Mixin.fromName(name);
            if (mixin != null) effects.mixins.put(mixin, mixinObject.getLong(name));
        }
        JSONObject cakeObject = object.optJSONObject("cakes", new JSONObject());
        for (String name : cakeObject.keySet()) {
            CenturyCake cake = CenturyCake.fromName(name);
            if (cake != null) effects.cakes.put(cake, cakeObject.getLong(name));
        }
        for (Object name : object.optJSONArray("disabled", new JSONArray())) {
            PotionEffectType type = PotionEffectType.fromName(String.valueOf(name));
            if (type != null) effects.disabled.add(type);
        }
        return effects;
    }
}
