package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.event.custom.BestiaryUpdateEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DatapointBestiary extends SkyBlockDatapoint<DatapointBestiary.PlayerBestiary> {
    /** Stored next to the kills, which are keyed by mob id. */
    private static final String CLAIMED_MILESTONE = "claimed_milestone";

    public DatapointBestiary(String key, PlayerBestiary value) {
        super(key, value, new Serializer<>() {
            @Override
            public String serialize(PlayerBestiary value) {
                JSONObject jsonObject = new JSONObject(value.mobs);
                if (value.claimedMilestone > 0) jsonObject.put(CLAIMED_MILESTONE, value.claimedMilestone);
                return jsonObject.toString();
            }

            @Override
            public PlayerBestiary deserialize(String json) {
                JSONObject jsonObject = new JSONObject(json);
                PlayerBestiary bestiary = new PlayerBestiary();
                bestiary.claimedMilestone = jsonObject.optInt(CLAIMED_MILESTONE);
                jsonObject.remove(CLAIMED_MILESTONE);

                for (String key : jsonObject.keySet()) {
                    bestiary.mobs.put(key, jsonObject.getInt(key));
                }

                return bestiary;
            }

            @Override
            public PlayerBestiary clone(PlayerBestiary value) {
                PlayerBestiary bestiary = new PlayerBestiary();
                bestiary.mobs.putAll(value.mobs);
                bestiary.claimedMilestone = value.claimedMilestone;
                return bestiary;
            }
        });
    }

    public DatapointBestiary(String key) {
        this(key, new PlayerBestiary());
    }

    @NoArgsConstructor
    @Getter
    public static class PlayerBestiary {
        private final Map<String, Integer> mobs = new HashMap<>();
        /** The last milestone whose rewards were claimed. */
        @Setter
        private int claimedMilestone;
        @Setter
        private SkyBlockPlayer attachedPlayer = null;

        public void set(String mobId, int amount) {
            BestiaryFamily family = BestiaryRegistry.family(mobId);
            int oldKills = family == null ? 0 : getKills(family);
            mobs.put(mobId, amount);

            if (attachedPlayer != null && family != null) {
                HypixelEventHandler.callCustomEvent(new BestiaryUpdateEvent(
                        attachedPlayer, family, oldKills, getKills(family)));
            }
        }

        public void set(BestiaryMob mob, int amount) {
            set(mob.getMobID(), amount);
        }

        public void increase(String mobId, int amount) {
            set(mobId, getAmount(mobId) + amount);
        }

        public void increase(BestiaryMob mob, int amount) {
            increase(mob.getMobID(), amount);
        }

        public int getAmount(BestiaryMob mob) {
            return getAmount(mob.getMobID());
        }

        public int getAmount(String mobId) {
            return mobs.getOrDefault(mobId, 0);
        }

        public int getKills(BestiaryFamily family) {
            int kills = 0;
            for (String mobId : family.mobIds()) {
                kills += getAmount(mobId);
            }
            return kills;
        }

        public int getTier(BestiaryFamily family) {
            return family.tier(getKills(family));
        }

        /** The tier of the family {@code mob} belongs to, 0 when the Bestiary does not list it. */
        public int getTier(BestiaryMob mob) {
            BestiaryFamily family = BestiaryRegistry.family(mob.getMobID());
            return family == null ? 0 : getTier(family);
        }

        public int getTotalTiers() {
            int tiers = 0;
            for (BestiaryFamily family : BestiaryRegistry.families()) {
                tiers += getTier(family);
            }
            return tiers;
        }

        public int getPestTiers() {
            int tiers = 0;
            for (BestiaryFamily family : BestiaryRegistry.families()) {
                if (family.pest()) tiers += getTier(family);
            }
            return tiers;
        }

        public int getMilestone() {
            return getTotalTiers() / BestiaryMilestones.TIERS_PER_MILESTONE;
        }
    }
}
