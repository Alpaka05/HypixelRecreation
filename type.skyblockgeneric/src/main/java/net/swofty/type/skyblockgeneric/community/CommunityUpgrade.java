package net.swofty.type.skyblockgeneric.community;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;

import java.util.List;
import java.util.function.IntFunction;

@Getter
public enum CommunityUpgrade {
    ISLAND_SIZE(Scope.PROFILE, Material.GRASS_BLOCK, "Island Size",
            "Expand your island by adding buildable space on all sides.",
            level -> (161 + 8 * level) + "x" + (161 + 8 * level),
            tier(2, 0), tier(4, 175), tier(6, 175), tier(8, 175), tier(10, 175), tier(10, 175),
            tier(10, 200), tier(10, 200), tier(10, 200), tier(10, 200)),
    MINION_SLOTS(Scope.PROFILE, Material.PLAYER_HEAD, "Minion Slots",
            "Gain extra Minion Slots for your island.",
            CommunityUpgrade::slots,
            tier(1, 0), tier(4, 0), tier(8, 0), tier(16, 0), tier(24, 0)),
    COINS_ALLOWANCE(Scope.PROFILE, Material.GOLD_INGOT, "Coins Allowance",
            "Earn some coins every day when you login.",
            level -> level * 10 + ",000 coins",
            tier(5, 0), tier(10, 0), tier(15, 0), tier(20, 0), tier(25, 0)),
    ACCESSORY_BAG(Scope.ACCOUNT, Material.REDSTONE_BLOCK, "Accessory Bag",
            "Unlock extra slots in your Accessory Bag.",
            level -> "+" + 2 * level + " slots",
            tier(4, 0), tier(6, 0), tier(8, 0), tier(10, 0), tier(14, 0), tier(18, 0)),
    MAGIC_FIND(Scope.ACCOUNT, Material.STICK, "Magic Find",
            "Gain a Magic Find bonus, increasing your odds of finding rare items.",
            level -> "+" + level + "✯ Magic Find",
            tier(1, 0), tier(2, 0), tier(4, 0), tier(8, 0), tier(16, 0)),
    BAZAAR_FLIPPER(Scope.ACCOUNT, Material.EMERALD, "Bazaar Flipper",
            "Manage more items at the same time and reduce the Bazaar tax.",
            level -> "+" + 7 * level + " orders, " + (1.25 - 0.125 * level) + "% tax",
            tier(5, 0), tier(10, 100)),
    ARMOR_WARDROBE(Scope.ACCOUNT, Material.LEATHER_CHESTPLATE, "Armor Wardrobe Slots",
            "Unlock extra slots in your Wardrobe.", CommunityUpgrade::slots,
            tier(6, 0), tier(6, 250), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500),
            tier(6, 500), tier(6, 500)),
    EQUIPMENT_WARDROBE(Scope.ACCOUNT, Material.BLACK_HARNESS, "Equipment Wardrobe Slots",
            "Unlock extra slots for equipment sets.", CommunityUpgrade::slots,
            tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250),
            tier(6, 250), tier(6, 250)),
    LOADOUTS(Scope.ACCOUNT, Material.BARREL, "Loadout Slots",
            "Unlock extra loadout slots.", CommunityUpgrade::slots,
            tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500),
            tier(6, 500), tier(6, 500));

    private final Scope scope;
    private final Material icon;
    private final String displayName;
    private final String description;
    private final IntFunction<String> effect;
    private final List<Tier> tiers;

    CommunityUpgrade(Scope scope, Material icon, String displayName, String description, IntFunction<String> effect,
                     Tier... tiers) {
        this.scope = scope;
        this.icon = icon;
        this.displayName = displayName;
        this.description = description;
        this.effect = effect;
        this.tiers = List.of(tiers);
    }

    private static String slots(int amount) {
        return "+" + amount + (amount == 1 ? " slot" : " slots");
    }

    private static Tier tier(int days, int gems) {
        return new Tier(days, gems);
    }

    public record Tier(int days, int gems) {
    }

    @Getter
    public enum Scope {
        PROFILE(SkyBlockDataHandler.Data.PROFILE_UPGRADES),
        ACCOUNT(SkyBlockDataHandler.Data.ACCOUNT_UPGRADES);

        private final SkyBlockDataHandler.Data data;

        Scope(SkyBlockDataHandler.Data data) {
            this.data = data;
        }
    }
}
