package net.swofty.type.island.tab;

import net.swofty.commons.text.Text;
import net.swofty.type.generic.tab.TablistModule;
import net.swofty.type.generic.tab.TablistSkinRegistry;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IslandGuestsModule extends TablistModule {
    @Override
    public List<TablistEntry> getEntries(HypixelPlayer player) {
        Locale l = player.getLocale();
        List<SkyBlockPlayer> guests = ((SkyBlockPlayer) player).getCurrentIsland().getGuests();
        ArrayList<TablistEntry> entries = new ArrayList<>(List.of(
                centered(Text.key("tablist.module.guests", guests.size()), l, TablistSkinRegistry.PURPLE)
        ));
        guests.stream().limit(19).forEach(guest ->
                entries.add(new TablistEntry(Text.of("{}", guest.getRankDisplayName()), TablistSkinRegistry.GRAY)));

        fillRestWithGray(entries);

        return entries;
    }
}
