package net.swofty.type.dwarvenmines.events;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.impl.OwnedGoblin;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.DiamondGoblin;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.GoldenGoblin;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.SkyMallBuff;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class ActionGoblinSpawn implements HypixelEventClass {
    private static final double GOBLIN_CHANCE = 0.001;
    private static final double DIAMOND_CHANCE = 0.0333;
    private static final Duration LIFETIME = Duration.ofSeconds(30);

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(CustomBlockBreakEvent event) {
        MineableBlock block = MineableBlock.get(event.getMaterial().block());
        if (block == null || !block.isDwarvenMetal() && block != MineableBlock.DWARVEN_GOLD) return;

        SkyBlockPlayer player = event.getPlayer();
        double chance = GOBLIN_CHANCE * HotmPerks.rareOccurrenceMultiplier(HotmService.activeTree(player),
                HotmAbilityService.isActive(player, HotmAbilityService.TUNNEL_VISION));
        if (HotmPerks.hasSkyMallBuff(player, SkyMallBuff.GOBLINS)) chance *= 10;
        if (ReforgeBonuses.has(new SkyBlockItem(player.getItemInMainHand()), "Ambered")) chance *= 1.4;
        if (ThreadLocalRandom.current().nextDouble() >= chance) return;

        Pos position = freeSpot(player.getInstance(), player.getPosition());
        boolean diamond = ThreadLocalRandom.current().nextDouble()
                < DIAMOND_CHANCE * EssencePerk.RETURN_TO_SENDER.getMultiplier(player);
        OwnedGoblin goblin = diamond ? new DiamondGoblin() : new GoldenGoblin();
        goblin.setOwner(player.getUuid());
        goblin.setInstance(player.getInstance(), position);
        goblin.scheduleRemove(LIFETIME);
        player.sendMessage(diamond ? "<6>A <b>Diamond Goblin <6>has spawned!" : "<6>A Golden Goblin has spawned!");
    }

    private static Pos freeSpot(Instance instance, Pos around) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 16; attempt++) {
            Point spot = new Pos(around.blockX() + random.nextInt(-4, 5) + 0.5, around.blockY(),
                    around.blockZ() + random.nextInt(-4, 5) + 0.5);
            if (!instance.isChunkLoaded(spot)) continue;
            Block floor = instance.getBlock(spot.sub(0, 1, 0));
            if (floor.solid() && instance.getBlock(spot).air() && instance.getBlock(spot.add(0, 1, 0)).air()) {
                return spot.asPos();
            }
        }
        return around;
    }
}
