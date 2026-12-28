package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.kuudra.KuudraPerk.Route;
import org.jetbrains.annotations.Nullable;

/** What the Perk Menu sells besides the tiered perks. */
@Getter
@RequiredArgsConstructor
public enum KuudraItem {
    AUTO_REVIVE("Auto Revive", Material.TOTEM_OF_UNDYING, null, 750, 29, 16,
            "Auto revives you on death with <a>50%<7> of your health, you can purchase multiple auto revives."),
    HUMAN_CANNONBALL("Human Cannonball", Material.PLAYER_HEAD, null, 80, 30, 25,
            "Climb into a cannon and get shot out! Great for getting around or flying into Kuudra's mouth!"),
    REMOTE_PERK_SHOP("Remote Perk Shop", Material.ENDER_CHEST, null, 0, 31, -1,
            "A handy item that allows you to open the Kuudra Perk Shop anywhere in the arena!"),
    LAVA_ROD("Elle's Lava Rod", Material.FISHING_ROD, null, 10, 32, 34,
            "When you don't have a lava fishing rod handy, Elle has you covered!"),
    PICKAXE("Elle's Pickaxe", Material.IRON_PICKAXE, null, 10, 33, 43,
            "When you don't have a pickaxe handy, Elle has you covered!"),
    MINIATURE_NUKE("Miniature Nuke", Material.TNT_MINECART, Route.CROWD_CONTROL, 500, -1, 23,
            "Purchase a miniature Nuke which you can detonate at any time, dealing <c>80.0%<7> max health true damage to all enemies in a <e>20 block<7> radius."),
    REVIVE_FINAL_KILLED("Revive Final Killed", Material.TOTEM_OF_UNDYING, Route.SUPPORT, 750, -1, 22,
            "Revive a player who has been final killed!"),
    REVIVE_DEAD("Revive Dead", Material.GOLDEN_APPLE, Route.SUPPORT, 500, -1, 23,
            "Revive a player who is dead!");

    static final int REMOTE_SHOP_COINS = 100_000;

    private final String displayName;
    private final Material icon;
    private final @Nullable Route route;
    private final int tokens;
    private final int menuSlot;
    private final int routeSlot;
    private final String description;

    public int cost(@Nullable Route route) {
        return this == HUMAN_CANNONBALL && route == Route.SPECIALIST ? tokens / 2 : tokens;
    }
}
