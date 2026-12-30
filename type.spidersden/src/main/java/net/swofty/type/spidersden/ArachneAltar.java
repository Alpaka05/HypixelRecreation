package net.swofty.type.spidersden;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.ArachneBoss;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.MobArachne;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.MobArachneCrystal;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class ArachneAltar {
    private static final Pos ALTAR = new Pos(-282.5, 49, -178.5);
    private static final int CALLINGS = 4;
    private static final int CALLING_SECONDS = 19;
    private static final int CRYSTAL_SECONDS = 21;

    private static int placedCallings;
    private static boolean awakening;
    private static ArachneBoss arachne;

    public static void init() {
        new InteractionEntity(2, 1, (player, _) -> offer((SkyBlockPlayer) player))
                .setInstance(HypixelConst.getInstanceContainer(), ALTAR);
    }

    private static void offer(SkyBlockPlayer player) {
        ItemType offering = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType();
        if (offering != ItemType.ARACHNE_KEEPER_FRAGMENT && offering != ItemType.ARACHNE_CRYSTAL) return;
        if (awakening || arachne != null && !arachne.isDead() && !arachne.isRemoved()) return;
        if (offering == ItemType.ARACHNE_CRYSTAL && placedCallings > 0) return;
        if (!player.removeItemFromPlayer(offering, 1)) return;

        if (offering == ItemType.ARACHNE_CRYSTAL) {
            announce(Text.of("<4>☄ <f>{} <e>placed an Arachne Crystal! Something is awakening!", player.getUsername()));
            awaken(new MobArachneCrystal(), CRYSTAL_SECONDS, "With your sacrifice.");
            return;
        }
        placedCallings++;
        Text placed = Text.of("<4>☄ <f>{} <e>placed an <9>Arachne's Calling<e>!", player.getUsername());
        if (placedCallings < CALLINGS) {
            announce(placed.append(" <7>(<e>{}<7>/<a>{}<7>)", placedCallings, CALLINGS));
            return;
        }
        placedCallings = 0;
        announce(placed.append(" Something is awakening! <7>(<a>{}<7>/<a>{}<7>)", CALLINGS, CALLINGS));
        say("Ahhhh...A Calling...");
        awaken(new MobArachne(), CALLING_SECONDS, "A befitting welcome!");
    }

    private static void awaken(ArachneBoss boss, int seconds, String greeting) {
        awakening = true;
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            awakening = false;
            arachne = boss;
            boss.setInstance(HypixelConst.getInstanceContainer(), ALTAR);
            say(greeting);
            say("The Era of Spiders begins now.");
            playersInSanctuary().forEach(player -> Autopet.fire(player, AutopetTrigger.BOSS_SPAWN,
                    AutopetOptions.ANY_BOSS, AutopetOptions.ARACHNE));
        }).delay(TaskSchedule.seconds(seconds)).schedule();
    }

    private static void say(String line) {
        announce(Text.of("<c>[BOSS] Arachne<f>: {}", line));
    }

    private static void announce(Text message) {
        playersInSanctuary().forEach(player -> player.sendMessage(message));
    }

    private static List<SkyBlockPlayer> playersInSanctuary() {
        return SkyBlockGenericLoader.getLoadedPlayers().stream().filter(player -> {
            SkyBlockRegion region = player.getRegion();
            return region != null && region.getType() == RegionType.ARACHNES_SANCTUARY;
        }).toList();
    }
}
