package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIAccountAndProfileUpgrades extends GUICommunityShop {
    private static final int[] PROFILE_SLOTS = {21, 22, 23, 24, 25};
    private static final int[] ACCOUNT_SLOTS = {30, 31, 32, 33, 34, 35, 39, 40, 41, 42, 43};

    public GUIAccountAndProfileUpgrades() {
        super(Category.ACCOUNT_AND_PROFILE_UPGRADES);
    }

    @Override
    protected void showItems(SkyBlockPlayer player) {
        set(19, ItemStacks.item(Material.HOPPER, """
                <a>Profile Upgrades
                <7>Upgrades for your current profile,
                <7>shared with your co-op."""));
        set(28, ItemStacks.item(Material.HOPPER, """
                <a>Account Upgrades
                <7>Upgrades for your SkyBlock account,
                <7>active on all of your profiles."""));
        showUpgrades(CommunityUpgrade.Scope.PROFILE, PROFILE_SLOTS);
        showUpgrades(CommunityUpgrade.Scope.ACCOUNT, ACCOUNT_SLOTS);
    }

    private void showUpgrades(CommunityUpgrade.Scope scope, int[] slots) {
        int index = 0;
        for (CommunityUpgrade upgrade : CommunityUpgrade.values()) {
            if (upgrade.getScope() == scope) set(upgradeItem(slots[index++], upgrade));
        }
    }

    private static GUIClickableItem upgradeItem(int slot, CommunityUpgrade upgrade) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                click((SkyBlockPlayer) p, upgrade);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                int level = CommunityUpgrades.getLevel(player, upgrade);
                int shownLevel = Math.min(level + 1, upgrade.getTiers().size());
                return ItemStacks.of(upgrade.getIcon(), Math.max(1, level),
                        Text.of("<a>{}", upgrade.getDisplayName(shownLevel)), lore(player, upgrade, level));
            }
        };
    }

    private static void click(SkyBlockPlayer player, CommunityUpgrade upgrade) {
        long now = System.currentTimeMillis();
        CommunityUpgrade.Tier next = CommunityUpgrades.getNextTier(player, upgrade);
        if (next == null) return;

        String name = upgrade.getDisplayName(CommunityUpgrades.getLevel(player, upgrade) + 1);
        long readyAt = CommunityUpgrades.getReadyAt(player, upgrade);
        if (readyAt == 0) {
            if (CommunityUpgrades.getUnderway(player, upgrade.getScope()) != null) {
                player.sendMessage("<c>You already have an upgrade underway!");
                return;
            }
            if (!CommunityUpgrades.start(player, upgrade, now)) {
                openStore(player);
                return;
            }
            player.sendMessage("<e>You started the <a>{} <e>upgrade!", name);
        } else {
            boolean claimed = readyAt <= now
                    ? CommunityUpgrades.claim(player, upgrade, now)
                    : CommunityUpgrades.skip(player, upgrade, now);
            if (!claimed) {
                openStore(player);
                return;
            }
        }
        if (CommunityUpgrades.getReadyAt(player, upgrade) == 0) {
            player.sendMessage("<e>You claimed the <a>{} <e>upgrade!", name);
        }
        player.playSuccessSound();
        new GUIAccountAndProfileUpgrades().open(player);
    }

    private static List<Text> lore(SkyBlockPlayer player, CommunityUpgrade upgrade, int level) {
        long now = System.currentTimeMillis();
        long readyAt = CommunityUpgrades.getReadyAt(player, upgrade);
        CommunityUpgrade.Tier next = CommunityUpgrades.getNextTier(player, upgrade);

        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<8>{} Upgrade", StringUtility.toNormalCase(upgrade.getScope().name())));
        if (next != null) {
            lore.add(Text.of("<8>Duration: {}", next.days() == 0 ? "Instant!" : next.days() + "d"));
        }
        lore.add(Text.empty());
        lore.addAll(Text.of("<7><wrap:32>{}</wrap>", upgrade.getDescription()).lines());
        lore.add(Text.empty());
        if (level > 0) lore.add(Text.of("<7>Current: <a>{}", upgrade.getEffect().apply(level)));
        if (next == null) {
            lore.add(Text.of("<a><l>MAXED OUT!"));
            return lore;
        }
        lore.add(Text.of("<7>Next tier: <a>{}", upgrade.getEffect().apply(level + 1)));
        lore.add(Text.empty());

        if (readyAt == 0) {
            lore.add(Text.of("<7>Cost"));
            lore.add(next.gems() == 0 ? Text.of("<a>FREE") : Text.of("<a>{:,} SkyBlock Gems", next.gems()));
            lore.add(Text.empty());
            if (CommunityUpgrades.getUnderway(player, upgrade.getScope()) != null) {
                lore.add(Text.of("<c>You already have an upgrade underway!"));
            } else {
                addAction(lore, player, next.gems(), "<e>Click to start upgrade!");
            }
        } else if (readyAt <= now) {
            lore.add(Text.of("<c>Click to claim!"));
        } else {
            int skipPrice = CommunityUpgrades.getSkipPrice(player, upgrade, now);
            lore.add(Text.of("<a>Currently upgrading!"));
            lore.add(Text.of("<7>Time left: <b>{}", StringUtility.formatTimeLeft(readyAt - now)));
            lore.add(Text.of("<7>Skip cost: <a>{:,} SkyBlock Gems", skipPrice));
            lore.add(Text.empty());
            addAction(lore, player, skipPrice, "<e>Click to skip!");
        }
        return lore;
    }

    private static void addAction(List<Text> lore, SkyBlockPlayer player, int gems, String action) {
        if (player.getGems() >= gems) lore.add(Text.of(action));
        else CANNOT_AFFORD.lines().map(Text::of).forEach(lore::add);
    }
}
