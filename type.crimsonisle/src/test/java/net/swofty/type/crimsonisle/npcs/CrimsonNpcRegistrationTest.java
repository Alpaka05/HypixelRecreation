package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.MinecraftServer;
import net.swofty.type.crimsonisle.TypeCrimsonIsleLoader;
import net.swofty.type.crimsonisle.npcs.faction.RescueGuard;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonNpcRegistrationTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void loaderRegistersEveryFactionAndDojoNpc() {
        List<HypixelNPC> npcs = new TypeCrimsonIsleLoader().getNPCs();
        Set<String> names = npcs.stream().map(npc -> npc.getClass().getSimpleName()).collect(Collectors.toSet());

        assertTrue(names.containsAll(Set.of("NPCElle", "NPCMageEmissary", "NPCBarbarianEmissary", "NPCPomtair",
                "NPCSirih", "NPCPablo", "NPCAvorius", "NPCMageRescueRecruiter", "NPCBarbarianRescueRecruiter",
                "NPCUndercoverAgent", "NPCHostage", "NPCMasterTao")), "registered: " + names);
        assertTrue(npcs.stream().anyMatch(RescueGuard.class::isInstance));
    }
}
