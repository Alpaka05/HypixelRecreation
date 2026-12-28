package net.swofty.type.crimsonisle.kuudra;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.network.packet.server.play.WorldEventPacket;
import net.minestom.server.instance.block.Block;
import net.minestom.server.worldevent.WorldEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.DrillComponent;
import net.swofty.type.skyblockgeneric.item.components.PickaxeComponent;

import java.util.Arrays;

/** Kuudra's stomach from the Burning Tier on. Destroying one of its pods stuns him. */
@RequiredArgsConstructor
class KuudraStomach {
    private static final double POD_DAMAGE = 5;
    private static final double DIG_TICKS = 10;
    /** The damage column of Mining Frenzy, next to its mining speed. */
    private static final double[] FRENZY_DAMAGE = {1, 1, 1.1, 1.1, 1.25, 1.25, 1.35, 1.5};
    private static final int BACTERIA_PER_PLAYER = 2;

    private final KuudraRun run;
    private final double[] pods = {100, 100, 100};
    private boolean visited;

    void swallow(KuudraMember member) {
        run.broadcast("{} <c>has been eaten by Kuudra!", member.getPlayer().getFullDisplayName());
        member.setInStomach(true);
        member.setMounted(KuudraMember.NOT_MOUNTED);
        member.setConsumedTicks(0);
        run.getSupplies().stopPicking(member);
        run.getSupplies().drop(member);
        member.getPlayer().teleport(KuudraArena.STOMACH);
        for (int index = 0; index < BACTERIA_PER_PLAYER; index++) {
            double angle = run.random().nextDouble() * 2 * Math.PI;
            run.getWaves().spawn(KuudraMobType.MAGMA_BACTERIA, KuudraArena.STOMACH.add(Math.cos(angle) * 10, 1, Math.sin(angle) * 10));
        }
        if (visited) return;
        visited = true;
        run.elle("Oh, funny seeing you here.", "What? Yes I am still alive, I landed inside Kuudra's belly here.",
                "It looks like if we <c>mine these purple pods<f>, we can do some <c>real damage<f> to Kuudra!",
                "Oh come on! What is it this time!", "I'll fight the mobs, you <c>focus on destroying those pods<f>!");
    }

    void startDigging(KuudraMember member, Point block) {
        SkyBlockItem tool = new SkyBlockItem(member.getPlayer().getItemInMainHand());
        boolean pickaxe = tool.hasComponent(PickaxeComponent.class) || tool.hasComponent(DrillComponent.class);
        member.setDiggingPod(member.isInStomach() && pickaxe ? KuudraArena.podAt(block) : -1);
        member.setDigProgress(0);
    }

    void tick(KuudraMember member) {
        int pod = member.getDiggingPod();
        if (pod < 0) return;
        member.setDigProgress(member.getDigProgress() + (1 + member.perk(KuudraPerk.MINING_FRENZY) / 100) / DIG_TICKS);
        if (member.getDigProgress() < 1) return;
        member.setDigProgress(0);
        pods[pod] -= POD_DAMAGE * FRENZY_DAMAGE[member.perkLevel(KuudraPerk.MINING_FRENZY)];
        Pos position = KuudraArena.PODS.get(pod);
        run.instance().sendGroupedPacket(new WorldEventPacket(WorldEvent.PARTICLES_DESTROY_BLOCK.id(), position,
                Block.PURPLE_STAINED_GLASS.stateId(), false));
        if (pods[pod] > 0) return;
        run.broadcast("{} <a>destroyed one of Kuudra's pods!", member.getPlayer().getFullDisplayName());
        run.onKuudraStunned();
    }

    double podHealth(int pod) {
        return pods[pod];
    }

    /** Throws everybody out again and lets the pods grow back. */
    void flush() {
        Arrays.fill(pods, 100);
        run.members().stream().filter(KuudraMember::isInStomach).forEach(member -> {
            member.setInStomach(false);
            member.setDiggingPod(-1);
            member.getPlayer().teleport(KuudraArena.CENTER.add(0, 0, 12));
        });
        run.getWaves().alive().stream().filter(mob -> mob.getType() == KuudraMobType.MAGMA_BACTERIA).forEach(run.getWaves()::remove);
    }
}
