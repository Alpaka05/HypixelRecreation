package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.event.custom.SkyBlockXPModificationEvent;
import net.swofty.type.skyblockgeneric.levels.SkyBlockEmblems;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCounter;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelStep;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.levels.causes.LevelCause;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DatapointSkyBlockExperience extends SkyBlockDatapoint<DatapointSkyBlockExperience.PlayerSkyBlockExperience> {
    private static final Serializer<PlayerSkyBlockExperience> serializer = new Serializer<>() {
        @Override
        public String serialize(PlayerSkyBlockExperience value) {
            JSONObject json = new JSONObject();
            json.put("values", value.getCompletedExperienceCauses().stream().map(SkyBlockLevelCause::getKey).toList());

            JSONObject counters = new JSONObject();
            value.counters.forEach((counter, amount) -> counters.put(counter.name(), amount));
            json.put("counters", counters);

            Map.Entry<SkyBlockEmblems, Integer> emblem = value.getCurrentEmblem();
            if (emblem != null) json.put("emblem", emblem.getKey().name() + ":" + emblem.getValue());
            return json.toString();
        }

        @Override
        public PlayerSkyBlockExperience deserialize(String json) {
            List<SkyBlockLevelCauseAbstr> experience = new ArrayList<>();

            JSONObject jsonObject = new JSONObject(json);
            jsonObject.getJSONArray("values").forEach((value) -> {
                SkyBlockLevelCauseAbstr cause = value instanceof String key ? SkyBlockLevelCause.getCause(key) : null;
                if (cause != null) experience.add(cause);
            });

            Map.Entry<SkyBlockEmblems, Integer> currentEmblem = null;
            if (jsonObject.has("emblem") && !jsonObject.isNull("emblem")) {
                String[] emblem = jsonObject.getString("emblem").split(":");
                currentEmblem = Map.entry(SkyBlockEmblems.valueOf(emblem[0]), Integer.parseInt(emblem[1]));
            }

            PlayerSkyBlockExperience value = new PlayerSkyBlockExperience(experience, currentEmblem);
            JSONObject counters = jsonObject.optJSONObject("counters");
            if (counters != null) {
                for (SkyBlockLevelCounter counter : SkyBlockLevelCounter.values()) {
                    if (counters.has(counter.name())) value.setCounter(counter, counters.getLong(counter.name()));
                }
            }
            return value;
        }

        @Override
        public PlayerSkyBlockExperience clone(PlayerSkyBlockExperience value) {
            PlayerSkyBlockExperience clone = new PlayerSkyBlockExperience(value.getCompletedExperienceCauses(), value.getCurrentEmblem());
            value.counters.forEach(clone::setCounter);
            return clone;
        }
    };

    public DatapointSkyBlockExperience(String key, PlayerSkyBlockExperience value) {
        super(key, value, serializer);
    }

    public DatapointSkyBlockExperience(String key) {
        this(key, new PlayerSkyBlockExperience());
    }

    @NoArgsConstructor
    @Getter
    public static class PlayerSkyBlockExperience {
        /** The statistics of the level are calculated on another thread. */
        private final Set<SkyBlockLevelCauseAbstr> completedExperienceCauses = ConcurrentHashMap.newKeySet();
        @Getter(AccessLevel.NONE)
        private final Map<SkyBlockLevelCounter, Long> counters = new ConcurrentHashMap<>();
        private Map.Entry<SkyBlockEmblems, Integer> currentEmblem = null;
        @Setter
        private SkyBlockPlayer attachedPlayer = null;
        @Getter(AccessLevel.NONE)
        private volatile @Nullable CachedXp cachedXp;

        public PlayerSkyBlockExperience(Collection<SkyBlockLevelCauseAbstr> completedExperienceCauses,
                                        Map.Entry<SkyBlockEmblems, Integer> currentEmblem) {
            this.completedExperienceCauses.addAll(completedExperienceCauses);
            this.currentEmblem = currentEmblem;
        }

        /**
         * Gets the current SkyBlock emblem, if available.
         *
         * @return the current {@link SkyBlockEmblems.SkyBlockEmblem}, or null if no emblem is set.
         */
        public @Nullable SkyBlockEmblems.SkyBlockEmblem getEmblem() {
            if (currentEmblem == null) return null;
            return currentEmblem.getKey().getEmblems().get(currentEmblem.getValue());
        }

        /**
         * Sets the current emblem by specifying the {@link SkyBlockEmblems} category and the associated emblem.
         *
         * @param emblems the {@link SkyBlockEmblems} category.
         * @param emblem the {@link SkyBlockEmblems.SkyBlockEmblem} to be set.
         */
        public void setEmblem(SkyBlockEmblems emblems, SkyBlockEmblems.SkyBlockEmblem emblem) {
            currentEmblem = Map.entry(emblems, emblems.getEmblems().indexOf(emblem));
        }

        /**
         * Checks if the player has already gained experience for the specified cause. Levels are causes too, they are
         * reached rather than completed.
         *
         * @param cause the {@link SkyBlockLevelCauseAbstr} representing the experience cause.
         * @return true if the cause has been completed, false otherwise.
         */
        public boolean hasExperienceFor(SkyBlockLevelCauseAbstr cause) {
            if (cause instanceof LevelCause level) return getLevel().asInt() >= level.getLevel();
            return completedExperienceCauses.contains(cause);
        }

        /**
         * Adds a new experience cause to the completed causes, and triggers an event if the player is online.
         * If the experience cause has already been completed, it does nothing.
         *
         * @param cause the {@link SkyBlockLevelCauseAbstr} to be added.
         */
        public void addExperience(@NonNull SkyBlockLevelCauseAbstr cause) {
            double oldXP = getTotalXP();
            if (completedExperienceCauses.add(cause)) announce(SkyBlockLevelTask.of(cause), oldXP);
        }

        public long getCounter(SkyBlockLevelCounter counter) {
            return counters.getOrDefault(counter, 0L);
        }

        public void setCounter(SkyBlockLevelCounter counter, long amount) {
            counters.put(counter, amount);
            cachedXp = null;
        }

        public void increaseCounter(SkyBlockLevelCounter counter) {
            setCounter(counter, getCounter(counter) + 1);
        }

        /** Adds what the player did for the task since the last time, announcing it as one gain. */
        public void refresh(SkyBlockLevelTask task) {
            double oldXP = getTotalXP();
            if (collect(task)) announce(task, oldXP);
        }

        /** Brings a profile up to date with everything it already did, whether or not that was worth anything back then. */
        public void refreshAll() {
            double oldXP = getTotalXP();
            boolean changed = false;
            for (SkyBlockLevelTask task : SkyBlockLevelTask.values()) changed |= collect(task);
            if (changed) announce(null, oldXP);
        }

        private boolean collect(SkyBlockLevelTask task) {
            boolean changed = false;
            for (SkyBlockLevelStep step : task.getSteps()) {
                if (step.completed() == null || completedExperienceCauses.contains(step.cause())) continue;
                if (step.completed().test(attachedPlayer)) changed |= completedExperienceCauses.add(step.cause());
            }
            for (SkyBlockLevelCounter counter : task.getCounters()) {
                long stored = getCounter(counter);
                long measured = counter.measure(attachedPlayer, stored);
                if (measured == stored) continue;
                setCounter(counter, measured);
                changed = true;
            }
            return changed;
        }

        private void announce(@Nullable SkyBlockLevelTask task, double oldXP) {
            if (attachedPlayer == null || getTotalXP() <= oldXP) return;
            HypixelEventHandler.callCustomEvent(new SkyBlockXPModificationEvent(attachedPlayer, task, oldXP, getTotalXP()));
        }

        /**
         * Returns a formatted display showing the player's progress to the next level.
         * This includes a visual loading bar based on the experience gained.
         *
         * @return a String representation of the next level's progress or "<c>MAX" if the maximum level is reached.
         */
        public String getNextLevelDisplay() {
            SkyBlockLevelRequirement level = getLevel();
            if (level.getNextLevel() == null) return "<c>MAX";

            String baseLoadingBar = "─────────────────";
            int completedLength = (int) ((double) getLevelXP() / level.getExperienceToNextLevel() * baseLoadingBar.length());

            return "<7><3><m>" + baseLoadingBar.substring(0, completedLength) + "<f>" + baseLoadingBar.substring(completedLength)
                    + "<r> <b>" + getLevelXP() + "<3>/<b>" + level.getExperienceToNextLevel() + " XP";
        }

        /** The experience gained since the current level was reached. */
        public int getLevelXP() {
            return (int) (getTotalXP() - getLevel().getExperience());
        }

        /**
         * Calculates and returns the total experience earned from all completed experience causes and counters.
         *
         * @return the total experience points as a {@link Double}.
         */
        public Double getTotalXP() {
            int completed = completedExperienceCauses.size();
            CachedXp cached = cachedXp;
            if (cached == null || cached.completedCauses() != completed) {
                double xp = completedExperienceCauses.stream().mapToDouble(SkyBlockLevelCauseAbstr::xpReward).sum();
                for (Map.Entry<SkyBlockLevelCounter, Long> counter : counters.entrySet()) {
                    xp += counter.getKey().xp(counter.getValue());
                }
                cached = new CachedXp(completed, xp);
                cachedXp = cached;
            }
            return cached.xp();
        }

        /**
         * Determines and returns the player's current level based on their total experience points.
         *
         * @return the current {@link SkyBlockLevelRequirement} for the player.
         */
        public SkyBlockLevelRequirement getLevel() {
            return SkyBlockLevelRequirement.getFromTotalXP(getTotalXP());
        }

        private record CachedXp(int completedCauses, double xp) {
        }
    }
}
