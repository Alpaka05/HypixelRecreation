package net.swofty.type.skyblockgeneric.community;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;

import java.util.List;
import java.util.function.IntFunction;

@Getter
public enum CommunityUpgrade {
    ISLAND_SIZE(Scope.PROFILE, new GUIMaterial(Material.GRASS_BLOCK), "Island Size",
            "Expand your island by adding buildable space on all sides.",
            level -> (161 + 8 * level) + "x" + (161 + 8 * level),
            tier(2, 0, 3), tier(4, 175, 3), tier(6, 175, 3), tier(8, 175, 3), tier(10, 175, 3), tier(10, 175, 3),
            tier(10, 200, 3), tier(10, 200, 3), tier(10, 200, 3), tier(10, 200, 3)),
    MINION_SLOTS(Scope.PROFILE, new GUIMaterial("2f93289a82bd2a06cbbe61b733cfdc1f1bd93c4340f7a90abd9bdda774109071"), "Minion Slots",
            "Gain extra Minion Slots for your island.",
            CommunityUpgrade::slots,
            tier(1, 0), tier(4, 0), tier(8, 0), tier(16, 0, 5), tier(24, 0, 4)),
    GUESTS_LIMIT(Scope.PROFILE, new GUIMaterial(Material.OAK_DOOR), "Guests Limit",
            "Allow extra guests to /visit your island at the same time.",
            level -> "+" + level + (level == 1 ? " guest" : " guests"),
            tier(2, 0), tier(4, 50), tier(6, 50), tier(8, 50), tier(16, 50)),
    COOP_SLOTS(Scope.PROFILE, new GUIMaterial(Material.PLAYER_HEAD), "Co-op Slots",
            "Use /coopadd to add more members to your co-op than usual.",
            CommunityUpgrade::slots,
            tier(0, 600), tier(0, 600), tier(0, 600)),
    COINS_ALLOWANCE(Scope.PROFILE, new GUIMaterial(Material.GOLD_INGOT), "Coins Allowance",
            "Earn some coins every day when you login.",
            level -> level * 10 + ",000 coins",
            tier(5, 0), tier(10, 0), tier(15, 0), tier(20, 0), tier(25, 0)),
    ENDER_CHEST_PAGES(Scope.ACCOUNT, new GUIMaterial(Material.ENDER_CHEST), "Ender Chest Pages",
            "Unlock additional pages in your Ender Chest.",
            level -> (1 + level) + " pages",
            tier(6, 0), tier(6, 75), tier(6, 150), tier(6, 150), tier(6, 150), tier(6, 150), tier(6, 150), tier(6, 150)),
    ACCESSORY_BAG(Scope.ACCOUNT, new GUIMaterial(Material.REDSTONE_BLOCK), "Accessory Bag",
            "Unlock extra slots in your Accessory Bag.",
            level -> "+" + 2 * level + " slots",
            tier(4, 0), tier(6, 0), tier(8, 0), tier(10, 0), tier(14, 0), tier(18, 0)),
    SACK_OF_SACKS(Scope.ACCOUNT, new GUIMaterial("80a077e248d142772ea800864f8c578b9d36885b29daf836b64a706882b6ec10"),
            "Sack of Sacks",
            "Unlock additional slots in your Sack of Sacks.",
            level -> "+" + 2 * level + " slots",
            tier(3, 0, 5), tier(6, 0, 5), tier(12, 100, 5), tier(12, 200, 5), tier(12, 200, 5), tier(12, 200, 5),
            tier(12, 300, 5), tier(12, 300, 5)),
    MAGIC_FIND(Scope.ACCOUNT, new GUIMaterial(Material.STICK), "Magic Find",
            "Gain a Magic Find bonus, increasing your odds of finding rare items.",
            level -> "+" + level + "✯ Magic Find",
            tier(1, 0), tier(2, 0), tier(4, 0), tier(8, 0), tier(16, 0)),
    BAZAAR_FLIPPER(Scope.ACCOUNT, new GUIMaterial(Material.EMERALD), "Bazaar Flipper",
            "Manage more items at the same time and reduce the Bazaar tax.",
            level -> "+" + 7 * level + " orders, " + (1.25 - 0.125 * level) + "% tax",
            tier(5, 0), tier(10, 100)),
    GARDEN_FARMING_FORTUNE(Scope.ACCOUNT, new GUIMaterial(Material.WHEAT), "Garden Farming Fortune",
            "Gain extra ☘ Farming Fortune while on the Garden.",
            level -> "+" + 4 * level + "☘ Farming Fortune",
            tier(3, 0), tier(5, 0), tier(7, 0), tier(10, 0), tier(12, 0), tier(15, 0), tier(18, 0), tier(21, 0),
            tier(25, 0), tier(30, 0)),
    ARMOR_WARDROBE(Scope.ACCOUNT, new GUIMaterial(Material.LEATHER_CHESTPLATE), "Armor Wardrobe Slots",
            "Unlock extra slots in your Wardrobe.", CommunityUpgrade::slots,
            tier(6, 0), tier(6, 250), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500),
            tier(6, 500), tier(6, 500)),
    EQUIPMENT_WARDROBE(Scope.ACCOUNT, new GUIMaterial(Material.BLACK_HARNESS), "Equipment Wardrobe Slots",
            "Unlock extra slots for equipment sets.", CommunityUpgrade::slots,
            tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250), tier(6, 250),
            tier(6, 250), tier(6, 250)),
    LOADOUTS(Scope.ACCOUNT, new GUIMaterial(Material.BARREL), "Loadout Slots",
            "Unlock extra loadout slots.", CommunityUpgrade::slots,
            tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500), tier(6, 500),
            tier(6, 500), tier(6, 500)),
    HOTM_SLOTS(Scope.ACCOUNT, new GUIMaterial("86f06eaa3004aeed09b3d5b45d976de584e691c0e9cade133635de93d23b9edb"), "HotM Slots",
            "Unlock extra Heart of the Mountain tree slots.", CommunityUpgrade::slots,
            tier(6, 150), tier(6, 150), tier(6, 150)),
    HOTF_SLOTS(Scope.ACCOUNT, new GUIMaterial(Material.OAK_SAPLING), "HotF Slots",
            "Unlock extra Heart of the Forest tree slots.", CommunityUpgrade::slots,
            tier(6, 150), tier(6, 150), tier(6, 150));

    private static final int DEFAULT_SKIP_GEMS_PER_HOUR = 6;

    private final Scope scope;
    private final GUIMaterial icon;
    private final String displayName;
    private final String description;
    private final IntFunction<String> effect;
    private final List<Tier> tiers;

    CommunityUpgrade(Scope scope, GUIMaterial icon, String displayName, String description, IntFunction<String> effect,
                     Tier... tiers) {
        this.scope = scope;
        this.icon = icon;
        this.displayName = displayName;
        this.description = description;
        this.effect = effect;
        this.tiers = List.of(tiers);
    }

    public String getDisplayName(int level) {
        return displayName + " " + StringUtility.getAsRomanNumeral(level);
    }

    private static String slots(int amount) {
        return "+" + amount + (amount == 1 ? " slot" : " slots");
    }

    private static Tier tier(int days, int gems) {
        return tier(days, gems, DEFAULT_SKIP_GEMS_PER_HOUR);
    }

    private static Tier tier(int days, int gems, int skipGemsPerHour) {
        return new Tier(days, gems, skipGemsPerHour);
    }

    public record Tier(int days, int gems, int skipGemsPerHour) {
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
