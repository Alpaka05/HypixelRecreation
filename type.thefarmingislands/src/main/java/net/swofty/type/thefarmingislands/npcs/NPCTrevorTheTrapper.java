package net.swofty.type.thefarmingislands.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.trapper.Trapper;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class NPCTrevorTheTrapper extends HypixelNPC {
    public NPCTrevorTheTrapper() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Trevor The Trapper", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "QoIYLQ7lIDDC4ujL6ZM2UjGlCxlz8eIf1DRQK/RSrOSOnP0Yy+D2YVS4+GdB585ZN5BfAOKFOY3xxwq0EkfZAbV03yF1eES401WMIp3RDYFskiTMAdZtS+naoZiPoL2RUbtnv6qOO7KeNwI7OZCM5jH6lIfrrducqcbL4CR7OLUFnB15KMdx6R8akC6eXNOU2PhNYyWXnJiAljilZq97bYkIYXkTetsv7Y6AX1NJWiFDPMy7cSsVZsJFHaOyJB4iyla9wTFvkeJR27EL3Ayal5a3ogbU7vBuC+njOny+63630WGCEpFZkpQOGxuzgjOPOXnvpy/cIi9R99RufUXNlArwzz7vkVq+azcha+WRvPJLEXSubfRTjvYGmxW+b5EORa3wVt+22aLpI4S0uVFgtFeqyOvpmMy85PTCft7nGi+miGFKaOE0kDDzC3mSuSTGnWnBxU03zMFprQCknBvwpz7hP3FfPbLf3rPTQxK02Za5DFb0RwA7NjqRHgJ6PwykK0YujDSaFl/6QKxxth4Pg0FkOiJezBxJjgO+oARPYVu7cCKk6ytV6m99O+IZ57/8lOQ7r6h/CKNY2hr1jpLw9Upvi14AIyIKY5FLdbLUZ5kzAdksGZ2ITm8D+4Sfby8Mb+nErP06qqZPLU4Tno5Of96DFKrRIkBlRDLQjtnlbHk=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTYxNzgxMTUyOTk0MCwKICAicHJvZmlsZUlkIiA6ICJhMjk1ODZmYmU1ZDk0Nzk2OWZjOGQ4ZGE0NzlhNDNlZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJWaWVydGVsdG9hc3RpaWUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjEwMmY4MjE0ODQ2MWNlZDFmN2I2MmUzMjZlYjJkYjNhOTRhMzNjYmE4MWQ0MjgxNDUyYWY0ZDhhZWNhNDk5MSIKICAgIH0KICB9Cn0=";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(281.5, 104, -542.5, 180, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        if (Trapper.huntOf(player) != null) {
            say(player, "You already have a mob spawned!");
            return;
        }
        int cooldown = Trapper.cooldownSeconds(player);
        if (cooldown > 0) {
            say(player, "Sorry I don't have any animals for you to hunt right now.");
            say(player, "Try coming back in " + cooldown + "s!");
            return;
        }
        say(player, "You will have 10 minutes to find the mob from when you accept the task.");
        player.sendMessage("<e>Accept the trapper's task to hunt the animal?");
        NPCOption.sendOption(player, "trevor", "Click an option:", List.of(
                NPCOption.Option.builder().key("YES").name("YES").color(NamedTextColor.GREEN).bold(true)
                        .action(_ -> startHunt(player)).build(),
                NPCOption.Option.builder().key("NO").name("NO").color(NamedTextColor.RED).bold(true)
                        .action(_ -> {
                        }).build()));
    }

    private static void startHunt(SkyBlockPlayer player) {
        if (Trapper.huntOf(player) != null || Trapper.cooldownSeconds(player) > 0) return;
        Trapper.start(player).thenAccept(animal -> {
            if (animal == null) {
                say(player, "I couldn't locate any animals. Come back in a little bit!");
                return;
            }
            say(player, "You can find your " + animal.getRarity().getColor() + "<l>" + animal.getRarity().name()
                    + "</l> <f>animal near the <e>" + animal.getLocation().getDisplayName() + "<f>.");
        });
    }

    private static void say(SkyBlockPlayer player, String line) {
        player.sendMessage("<e>[NPC] Trevor<f>: " + line);
    }
}
