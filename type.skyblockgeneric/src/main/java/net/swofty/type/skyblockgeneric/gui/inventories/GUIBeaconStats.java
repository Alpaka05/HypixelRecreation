package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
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
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Chooses the statistic the beacon grants the whole profile. */
public class GUIBeaconStats extends StatelessView {
    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 20, 21, 22, 23, 24};

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Profile Stats", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 39, ctx);
        Components.close(layout, 40);
        for (BeaconStat stat : BeaconStat.values()) {
            layout.slot(SLOTS[stat.ordinal()], (_, c) -> {
                IslandBeacon beacon = IslandBeacons.of((SkyBlockPlayer) c.player());
                boolean active = beacon.stat() == stat;
                return ItemStacks.item(active ? Material.LIME_DYE : Material.GRAY_DYE, active ? """
                        <a>{}
                        <7>Bonus: {}

                        <a>Currently active!""" : """
                        <a>{}
                        <7>Bonus: {}

                        <e>Click to select!""", stat.getStatistic().getDisplayName(), GUIBeacon.statLine(stat, beacon));
            }, (_, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                IslandBeacon beacon = IslandBeacons.of(player);
                if (beacon.tier() > 0) IslandBeacons.save(player, beacon.withStat(stat));
                c.session(DefaultState.class).refresh();
            });
        }
    }
}
