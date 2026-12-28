package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.AnimalConfiguration;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.Function;
import java.util.function.Predicate;

public abstract class CrimsonNpc extends HypixelNPC {
    private static final String TEXTURE = "eyJ0aW1lc3RhbXAiOjE1NTkxNDEyMjMzNjIsInByb2ZpbGVJZCI6ImEyZjgzNDU5NWM4OTRhMjdhZGQzMDQ5NzE2Y2E5MTBjIiwicHJvZmlsZU5hbWUiOiJiUHVuY2giLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJmNjlhYjJmNGU3MzQxYWMyNjI1OTcwODNjYTM4YWQwMWJmYmJmODczMGZiZmJkZDEwY2E5MGFlZTMzN2EyZGQifX19";
    private static final String SIGNATURE = "Ubs3ogFzpCcDZZQiNcIrTQTykcnJsac0Fm+mXYMFVh7CNuTdmGlcJcqdb8fXmBJFOfO9/8zAxKVyn3YVehkzzFdHJyMiPqK++arqf0eBNElbON9LUlPvOGca7JCBYBJdZWbpTS3lbzL9VZRoba9GmM0XZfvunZyLTF671JrKT0adDREe4B7HJaqmLAPOXZlzQokxeyN0oqXAPThkQPcR2UzKNQpwAAPiQhrPc7dTvikw9sHOVPX9GsTsqUAjh1vQOZl4DeALMZwG5Clzc+SDWAa5hgNn15SVCWlbPcsumGziXo1EPhYrx5XbGkDS/9OE+y7/7qMQE1YAUoVw4umREJ5YoqWfv5Elko1dOkF6HfVLuyglFIoJenPJ6/jy7C1tNpHbCG/xOKBeMAGR1+YNCIm3JWzgZbFDMpKjFhfgQEOaLPsQPLPxAYA+RjNRpQpXSke8Zfi64j2j85G4gCcOy8zxlYjHdKgxiZNSIs2cyLSU87BdJFaVBKkQvnB5z9AsJu6u1OoC0A4NakRDQyhjzn93RO8i6LoF2MQshEbBn/2q1ja/KfIw4ZjsK11G7xTP+qnVdkXzgC0eGwnfAqkltbfbmwnGVShe0+cVF3FNs+C/j2BtjptUm7Fhw7nu/I40J+u+jTA/NdZl4JWGCIDIzsawACfO14Xt5DjrmtcY24U=";

    protected CrimsonNpc(String name, EntityType type, Pos position) {
        this(name, type, _ -> position, _ -> true);
    }

    protected CrimsonNpc(String name, EntityType type, Function<SkyBlockPlayer, Pos> position,
                         Predicate<SkyBlockPlayer> visible) {
        super(type == EntityType.PLAYER
                ? new Human(name, position, visible)
                : new Animal(name, type, position, visible));
    }

    private static String[] hologramLines(String name) {
        return new String[]{name, "<e><l>CLICK"};
    }

    private static final class Human extends HumanConfiguration {
        private final String name;
        private final Function<SkyBlockPlayer, Pos> position;
        private final Predicate<SkyBlockPlayer> visible;

        private Human(String name, Function<SkyBlockPlayer, Pos> position, Predicate<SkyBlockPlayer> visible) {
            this.name = name;
            this.position = position;
            this.visible = visible;
        }

        @Override
        public String[] holograms(HypixelPlayer player) {
            return hologramLines(name);
        }

        @Override
        public String texture(HypixelPlayer player) {
            return TEXTURE;
        }

        @Override
        public String signature(HypixelPlayer player) {
            return SIGNATURE;
        }

        @Override
        public Pos position(HypixelPlayer player) {
            return position.apply((SkyBlockPlayer) player);
        }

        @Override
        public boolean visible(HypixelPlayer player) {
            return visible.test((SkyBlockPlayer) player);
        }

        @Override
        public boolean looking(HypixelPlayer player) {
            return true;
        }

        @Override
        public String chatName(HypixelPlayer player) {
            return name;
        }
    }

    private static final class Animal extends AnimalConfiguration {
        private final String name;
        private final EntityType type;
        private final Function<SkyBlockPlayer, Pos> position;
        private final Predicate<SkyBlockPlayer> visible;

        private Animal(String name, EntityType type, Function<SkyBlockPlayer, Pos> position,
                       Predicate<SkyBlockPlayer> visible) {
            this.name = name;
            this.type = type;
            this.position = position;
            this.visible = visible;
        }

        @Override
        public EntityType entityType() {
            return type;
        }

        @Override
        public String[] holograms(HypixelPlayer player) {
            return hologramLines(name);
        }

        @Override
        public Pos position(HypixelPlayer player) {
            return position.apply((SkyBlockPlayer) player);
        }

        @Override
        public boolean visible(HypixelPlayer player) {
            return visible.test((SkyBlockPlayer) player);
        }

        @Override
        public boolean looking(HypixelPlayer player) {
            return true;
        }

        @Override
        public String chatName(HypixelPlayer player) {
            return name;
        }
    }

    protected static DialogueSet lines(String key, String... lines) {
        return DialogueSet.builder().key(key).lines(lines).build();
    }
}
