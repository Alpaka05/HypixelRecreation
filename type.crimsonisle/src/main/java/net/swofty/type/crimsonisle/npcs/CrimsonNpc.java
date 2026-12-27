package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.AnimalConfiguration;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.entity.npc.configuration.NPCConfiguration;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public abstract class CrimsonNpc extends HypixelNPC {

    protected CrimsonNpc(String name, CrimsonLook look, Pos position, Predicate<SkyBlockPlayer> visible) {
        super(look == CrimsonLook.PIGLIN
                ? piglin(name, position, visible)
                : human(name, look, position, visible));
    }

    protected boolean hasSpoken(SkyBlockPlayer player, String topic) {
        return spokenTopics(player).getValue().contains(topicKey(topic));
    }

    protected void markSpoken(SkyBlockPlayer player, String topic) {
        DatapointStringList topics = spokenTopics(player);
        if (topics.getValue().contains(topicKey(topic))) return;

        List<String> spoken = topics.getValue();
        spoken.add(topicKey(topic));
        topics.setValue(spoken);
    }

    protected void setRandomDialogue(SkyBlockPlayer player, String keyPrefix, int amount) {
        setDialogue(player, keyPrefix + ThreadLocalRandom.current().nextInt(amount));
    }

    private String topicKey(String topic) {
        return getClass().getSimpleName() + ":" + topic;
    }

    private static DatapointStringList spokenTopics(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SPOKEN_NPCS, DatapointStringList.class);
    }

    private static NPCConfiguration piglin(String name, Pos position, Predicate<SkyBlockPlayer> visible) {
        return new AnimalConfiguration() {
            @Override
            public EntityType entityType() {
                return EntityType.PIGLIN;
            }

            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{name, "<e><l>CLICK"};
            }

            @Override
            public String chatName(HypixelPlayer player) {
                return name;
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return position;
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return visible.test((SkyBlockPlayer) player);
            }
        };
    }

    private static NPCConfiguration human(String name, CrimsonLook look, Pos position, Predicate<SkyBlockPlayer> visible) {
        return new HumanConfiguration() {
            @Override
            public String texture(HypixelPlayer player) {
                return look.getTexture();
            }

            @Override
            public String signature(HypixelPlayer player) {
                return look.getSignature();
            }

            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{name, "<e><l>CLICK"};
            }

            @Override
            public String chatName(HypixelPlayer player) {
                return name;
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return position;
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return visible.test((SkyBlockPlayer) player);
            }
        };
    }
}
