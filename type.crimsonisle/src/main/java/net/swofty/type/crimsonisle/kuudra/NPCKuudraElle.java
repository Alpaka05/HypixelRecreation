package net.swofty.type.crimsonisle.kuudra;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.crimsonisle.npcs.CrimsonLook;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;

/** Elle at the end of the bridge, who starts the fight and brings players back afterwards. */
class NPCKuudraElle extends HypixelNPC {
    private final KuudraRun run;

    NPCKuudraElle(KuudraRun run) {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<c>Elle", "<e><l>CLICK"};
            }

            @Override
            public String chatName(HypixelPlayer player) {
                return "<c>Elle";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return CrimsonLook.ELLE.getTexture();
            }

            @Override
            public String signature(HypixelPlayer player) {
                return CrimsonLook.ELLE.getSignature();
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return run.isEnded() ? KuudraArena.CENTER.add(0, 0, 9) : KuudraArena.ELLE;
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return run.isWaiting() || run.isEnded();
            }

            @Override
            public Instance instance() {
                return run.instance();
            }
        });
        this.run = run;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        KuudraPlayer player = (KuudraPlayer) event.player();
        if (run.isWaiting()) run.toggleReady(player);
        else if (run.isEnded()) run.sendBack(player);
    }
}
