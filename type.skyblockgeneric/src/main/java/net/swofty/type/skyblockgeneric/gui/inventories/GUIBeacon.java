package net.swofty.type.skyblockgeneric.gui.inventories;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.beacon.BeaconStat;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacons;
import net.swofty.type.skyblockgeneric.potion.Consumables;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIBeacon extends StatelessView {
    private static final Duration REFRESH_INTERVAL = Duration.ofSeconds(1);
    private static final List<String> EFFECTS = List.of("<f>+50 Speed", "<a>Jump Boost II", "<6>Haste II",
            "<c>Regeneration II", "<c>+40 Strength <7>and <a>+40 Defense");

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Beacon", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);
        layout.autoUpdating(10, (_, c) -> minionBuff(beacon(c)), REFRESH_INTERVAL);
        layout.autoUpdating(12, (_, c) -> beaconEffect(beacon(c)), REFRESH_INTERVAL);
        layout.autoUpdating(14, (_, c) -> profileStats(beacon(c)),
                (_, c) -> c.player().openView(new GUIBeaconStats()), REFRESH_INTERVAL);
        layout.autoUpdating(16, (_, c) -> beaconPower(beacon(c)), (_, c) -> insertCrystal(c), REFRESH_INTERVAL);
    }

    private static IslandBeacon beacon(ViewContext ctx) {
        return IslandBeacons.of((SkyBlockPlayer) ctx.player());
    }

    private static void insertCrystal(ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        long now = System.currentTimeMillis();
        if (!IslandBeacons.insertCrystal(player, ItemType.SCORCHED_POWER_CRYSTAL, now)
                && !IslandBeacons.insertCrystal(player, ItemType.POWER_CRYSTAL, now)) {
            player.sendMessage("<c>You don't have any Power Crystals!");
            return;
        }
        ctx.session(DefaultState.class).refresh();
    }

    private static ItemStack.Builder minionBuff(IslandBeacon beacon) {
        long now = System.currentTimeMillis();
        return ItemStacks.item(Material.GOLDEN_PICKAXE, """
                <a>Minion Buff
                <7>Increases the speed of all minions
                <7>on your island.

                <7>Current buff: <a>+{}%""", beacon.minionSpeed(now));
    }

    private static ItemStack.Builder beaconEffect(IslandBeacon beacon) {
        List<Text> lore = new ArrayList<>(List.of(Text.of("<7>Effects for the owners of this"), Text.of("<7>island while they are on it."),
                Text.empty()));
        for (int tier = 1; tier <= IslandBeacon.MAX_TIER; tier++) {
            lore.add(Text.of(tier <= beacon.tier() ? "<a>✔ <7>Tier {:roman}: {}" : "<c>✖ <7>Tier {:roman}: {}",
                    tier, Text.of(EFFECTS.get(tier - 1))));
        }
        return ItemStacks.item(Material.POTION, 1, Text.of("<a>Beacon Effect"), lore);
    }

    private static ItemStack.Builder profileStats(IslandBeacon beacon) {
        Text active = beacon.stat() == null ? Text.of("<c>No active profile stat bonus set!")
                : Text.of("<7>Active: {}", statLine(beacon.stat(), beacon));
        return ItemStacks.item(Material.NETHER_STAR, """
                <a>Profile Stats
                <7>Grants a stat to all members of this
                <7>profile, wherever they are.

                {}

                <e>Click to change!""", active);
    }

    private static ItemStack.Builder beaconPower(IslandBeacon beacon) {
        long now = System.currentTimeMillis();
        Text power = beacon.isPowered(now)
                ? Text.of("<7>Power Remaining: <a>{}", Consumables.formatHours(beacon.poweredUntil() - now))
                : Text.of("<c>Beacon Deactivated - No Power Remaining");
        return ItemStacks.item(beacon.isPowered(now) ? Material.BEACON : Material.GLASS, """
                <a>Beacon Power
                <7>A <d>Power Crystal <7>powers this beacon
                <7>for <3>48 hours<7>.

                {}

                <e>Click to insert a Power Crystal!""", power);
    }

    static Text statLine(BeaconStat stat, IslandBeacon beacon) {
        return Text.of("<a>+{} <stat:" + stat.getStatistic().name().toLowerCase() + ">", StringUtility.decimalify(
                stat.amount(beacon.tier(), beacon.isScorched(System.currentTimeMillis())), 1));
    }
}
